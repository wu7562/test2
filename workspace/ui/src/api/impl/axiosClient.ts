import axios, { AxiosHeaders, type InternalAxiosRequestConfig } from 'axios'
import { shouldEncode } from '@/config/featureFlags'

const REQUEST_TIMEOUT = 120000

const axiosClient = axios.create({
  baseURL: '',
  timeout: REQUEST_TIMEOUT,
  withCredentials: true,
})

axiosClient.defaults.headers.common = new AxiosHeaders({
  'Content-Type': 'application/json;charset=UTF-8',
  'Access-Control-Allow-Origin': '*',
})

const toBase64Url = (input: string): string => {
  if (input.length === 0) {
    return ''
  }
  const bytes = new TextEncoder().encode(input)
  let binary = ''
  for (let index = 0; index < bytes.length; index++) {
    binary += String.fromCharCode(bytes[index])
  }
  return btoa(binary).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '')
}

const isPlainObject = (value: unknown): value is Record<string, unknown> =>
  Object.prototype.toString.call(value) === '[object Object]'

const encodeScalar = (value: unknown): string | undefined => {
  if (value === null || value === undefined) {
    return undefined
  }
  if (value instanceof Date) {
    return toBase64Url(value.toISOString())
  }
  switch (typeof value) {
    case 'string':
      return toBase64Url(value)
    case 'number':
    case 'bigint':
    case 'boolean':
      return toBase64Url(value.toString())
    default:
      try {
        return toBase64Url(JSON.stringify(value))
      } catch (_error) {
        return undefined
      }
  }
}

const encodeParamValue = (value: unknown): string | string[] | undefined => {
  if (Array.isArray(value)) {
    const encoded = value
      .map((item) => encodeScalar(item))
      .filter((item): item is string => item !== undefined)
    return encoded.length > 0 ? encoded : undefined
  }
  return encodeScalar(value)
}

const encodePlainParams = (params: Record<string, unknown>): Record<string, unknown> => {
  const encoded: Record<string, unknown> = {}
  Object.entries(params).forEach(([key, value]) => {
    const nextValue = encodeParamValue(value)
    if (Array.isArray(nextValue)) {
      if (nextValue.length > 0) {
        encoded[key] = nextValue
      }
      return
    }
    if (nextValue !== undefined) {
      encoded[key] = nextValue
    }
  })
  return encoded
}

const encodeSearchParams = (params: URLSearchParams): URLSearchParams => {
  const encoded = new URLSearchParams()
  params.forEach((value, key) => {
    const nextValue = encodeScalar(value)
    if (nextValue !== undefined) {
      encoded.append(key, nextValue)
    }
  })
  return encoded
}

const isFormData = (value: unknown): value is FormData =>
  typeof FormData !== 'undefined' && value instanceof FormData

const ensureHeaders = (config: InternalAxiosRequestConfig) => {
  if (!config.headers) {
    config.headers = new AxiosHeaders()
  } else if (!(config.headers instanceof AxiosHeaders)) {
    config.headers = AxiosHeaders.from(config.headers)
  }
  return config.headers
}

const stringifyDataIfNeeded = (config: InternalAxiosRequestConfig): void => {
  if (config.data === undefined || config.data === null) {
    return
  }
  if (typeof config.data === 'string' || isFormData(config.data)) {
    return
  }
  const headers = ensureHeaders(config)
  if (!headers.get('Content-Type')) {
    headers.set('Content-Type', 'application/json;charset=UTF-8')
  }
  config.data = JSON.stringify(config.data)
}

type EncodeResult<T> = {
  value: T
  encoded: boolean
}

const shouldDropValue = (value: unknown): boolean => value === undefined

const encodeJsonNode = (value: unknown): EncodeResult<unknown> => {
  if (value === null) {
    return { value: null, encoded: false }
  }
  if (value === undefined) {
    return { value: undefined, encoded: false }
  }
  if (Array.isArray(value)) {
    const next: unknown[] = []
    let encoded = false
    value.forEach((item) => {
      const result = encodeJsonNode(item)
      if (!shouldDropValue(result.value)) {
        next.push(result.value)
      }
      if (result.encoded) {
        encoded = true
      }
    })
    return { value: next, encoded }
  }
  if (isPlainObject(value)) {
    const next: Record<string, unknown> = {}
    let encoded = false
    Object.entries(value as Record<string, unknown>).forEach(([key, inner]) => {
      const result = encodeJsonNode(inner)
      if (!shouldDropValue(result.value)) {
        next[key] = result.value
      }
      if (result.encoded) {
        encoded = true
      }
    })
    return { value: next, encoded }
  }

  const scalar = encodeScalar(value)
  if (scalar === undefined) {
    return { value: undefined, encoded: false }
  }
  return { value: scalar, encoded: true }
}

const encodeFormDataEntries = (formData: FormData): EncodeResult<FormData> => {
  let encoded = false
  const next = new FormData()
  formData.forEach((value, key) => {
    if (typeof value === 'string') {
      const encodedValue = encodeScalar(value)
      if (encodedValue !== undefined) {
        next.append(key, encodedValue)
        encoded = true
        return
      }
    }
    next.append(key, value)
  })
  return { value: next, encoded }
}

const encodeParamsIfNeeded = (
  config: InternalAxiosRequestConfig,
  headers: ReturnType<typeof ensureHeaders>,
  isDev: boolean
): boolean => {
  const params = config.params
  if (!params) {
    return false
  }

  if (params instanceof URLSearchParams) {
    const original = isDev ? new URLSearchParams(params.toString()) : undefined
    const encoded = encodeSearchParams(params)
    config.params = encoded
    const hasValues = [...encoded.keys()].length > 0
    if (hasValues && isDev && original) {
      try {
        const snapshot: Record<string, string[]> = {}
        original.forEach((value, key) => {
          if (!snapshot[key]) {
            snapshot[key] = []
          }
          snapshot[key].push(value)
        })
        headers.set('X-Plain-Preview', JSON.stringify(snapshot).slice(0, 1024))
      } catch (error) {
        // ignore diagnostic failures
      }
    }
    return hasValues
  }

  if (isPlainObject(params)) {
    const original = isDev ? { ...(params as Record<string, unknown>) } : undefined
    const encoded = encodePlainParams(params as Record<string, unknown>)
    config.params = encoded
    const hasValues = Object.keys(encoded).length > 0
    if (hasValues && isDev && original) {
      try {
        const snapshot = JSON.stringify(original).slice(0, 1024)
        headers.set('X-Plain-Preview', snapshot)
      } catch (error) {
        // ignore diagnostic failures
      }
    }
    return hasValues
  }
  return false
}

const encodeBodyIfNeeded = (config: InternalAxiosRequestConfig): boolean => {
  const data = config.data
  if (data === undefined || data === null) {
    return false
  }

  if (isFormData(data)) {
    const result = encodeFormDataEntries(data)
    if (result.encoded) {
      config.data = result.value
    }
    return result.encoded
  }

  if (typeof data === 'string') {
    try {
      const parsed = JSON.parse(data)
      const result = encodeJsonNode(parsed)
      if (result.encoded) {
        config.data = result.value
        return true
      }
      return false
    } catch (_error) {
      const scalar = encodeScalar(data)
      if (scalar !== undefined) {
        config.data = scalar
        return true
      }
      return false
    }
  }

  if (Array.isArray(data) || isPlainObject(data)) {
    const result = encodeJsonNode(data)
    if (result.encoded) {
      config.data = result.value
    } else {
      config.data = result.value
    }
    return result.encoded
  }

  const scalar = encodeScalar(data)
  if (scalar !== undefined) {
    config.data = scalar
    return true
  }
  return false
}

axiosClient.interceptors.request.use((config) => {
  const url = config.url ?? ''
  const encode = shouldEncode(url)
  const headers = ensureHeaders(config)
  const isDev = process.env.NODE_ENV === 'development'
  let encoded = false

  if (encode) {
    encoded = encodeParamsIfNeeded(config, headers, isDev) || encoded
    encoded = encodeBodyIfNeeded(config) || encoded
    if (encoded) {
      headers.set('X-Encoded-With', 'base64url')
    } else {
      headers.delete('X-Encoded-With')
      if (isDev) {
        headers.delete('X-Plain-Preview')
      }
    }
  } else {
    headers.delete('X-Encoded-With')
    if (isDev) {
      headers.delete('X-Plain-Preview')
    }
  }

  stringifyDataIfNeeded(config)
  return config
})

export default axiosClient
