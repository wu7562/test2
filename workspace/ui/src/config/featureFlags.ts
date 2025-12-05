import rawConfig from '@/assets/config.json'

const truthyValues = new Set(['1', 'true', 'yes', 'on'])

const envToggleRaw =
  typeof process !== 'undefined' && process.env && process.env.VITE_ENABLE_BASE64
    ? process.env.VITE_ENABLE_BASE64
    : ''

const envToggle = envToggleRaw.toString().trim().toLowerCase()

const globalEnabled = envToggle
  ? truthyValues.has(envToggle)
  : rawConfig.RequestEncoding?.base64 === true

const envTargetsRaw =
  typeof process !== 'undefined' && process.env && process.env.VITE_BASE64_TARGETS
    ? process.env.VITE_BASE64_TARGETS
    : ''

const envTargets = envTargetsRaw
  .toString()
  .split(',')
  .map((item: string) => item.trim())
  .filter((item: string) => item.length > 0)

const configTargets = rawConfig.RequestEncoding?.targets ?? []

const targets = envTargets.length > 0 ? envTargets : configTargets

export function shouldEncode(url: string | null | undefined): boolean {
  if (!globalEnabled) {
    return false
  }
  if (!url) {
    return false
  }
  if (targets.length === 0) {
    return true
  }
  return targets.some((prefix: string) => url.startsWith(prefix))
}

export function isBase64EncodingEnabled(): boolean {
  return globalEnabled
}

export function getEncodingTargets(): readonly string[] {
  return targets
}
