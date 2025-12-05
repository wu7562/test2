import { isMobileApp } from '@/util/cookies'

/**
 * プラットフォームに応じて画面遷移を行う
 * @param url 遷移先url
 */
export function platformTrans(url: string): void {
  if (isMobileApp()) {
    location.href = url
  } else {
    window.open(url)
  }
}

/**
 * プラットフォームに応じてブラウザバックを行う
 */
export function platformTabclose(): void {
  if (isMobileApp()) {
    history.back()
  } else {
    window.close()
  }
}
