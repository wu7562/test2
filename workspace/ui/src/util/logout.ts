import { deleteCookiesWhenLogout } from '@/util/cookies'

const LOGOUT_ENDPOINT = () => `${window.location.origin}/auth/logout`

const isBrowserEnvironment = (): boolean => typeof window !== 'undefined'

const clearWebStorage = (): void => {
  if (!isBrowserEnvironment()) {
    return
  }
  try {
    window.sessionStorage?.clear()
  } catch {
    // sessionStorage might be unavailable (e.g., in private mode); ignore
  }
  try {
    window.localStorage?.clear()
  } catch {
    // localStorage might be unavailable; ignore
  }
}

const clearCacheStorage = async (): Promise<void> => {
  if (!isBrowserEnvironment() || !('caches' in window)) {
    return
  }
  try {
    const keys = await window.caches.keys()
    await Promise.all(keys.map((key) => window.caches.delete(key)))
  } catch {
    // Cache API may be unavailable or fail; ignore
  }
}

const requestBackendLogout = async (): Promise<void> => {
  if (!isBrowserEnvironment()) {
    return
  }
  try {
    await fetch(LOGOUT_ENDPOINT(), {
      method: 'GET',
      credentials: 'include',
      cache: 'no-store',
    })
  } catch {
    // Backend logout request failed; proceed with redirect regardless
  }
}

export async function performLogout(redirectUrl?: string): Promise<void> {
  if (!isBrowserEnvironment()) {
    return
  }

  deleteCookiesWhenLogout()
  clearWebStorage()
  await clearCacheStorage()

  const defaultTarget = LOGOUT_ENDPOINT()
  const target = redirectUrl && redirectUrl.trim().length > 0 ? redirectUrl : defaultTarget

  if (target === defaultTarget) {
    window.location.assign(defaultTarget)
    return
  }

  await requestBackendLogout()
  window.location.assign(target)
}
