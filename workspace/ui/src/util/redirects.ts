import router from '@/router'
import { getAuth, getLoginType } from '@/util/cookies'
import { setParams as setParamsErr } from '@/util/errCodeParam'
import * as Names from '@/router/names'

/**
 * システムエラー画面へリダイレクトする
 * @param errcd エラーコード
 */
export function redirectError(errcd: string): void {
  // Always go through the error page; logout is handled there via the 戻る button.
  setParamsErr.errCode = (errcd || '').trim()
  router.push({ name: Names.ERROR })
}

/**
 * ログイン画面へリダイレクトする
 */
export function redirectLogin(): void {
  const loginType = getLoginType()
  // backend sets Cookie "type": oauth2=1, database=0
  if (loginType === '1') {
    window.location.assign(window.location.origin + '/auth/logout')
    return
  }
  // default (database/独自ログインや不明値) -> 独自ログイン画面
  window.location.assign(window.location.origin + '/login.html')
}

/**
 * パスワード変更画面へリダイレクトする
 */
export function redirectPassChange(): void {
  router.push({ name: Names.PASSWORD_CHANGE })
}

/**
 * アプリアップデート画面へリダイレクトする
 */
export function redirectAppUpdate(): void {
  router.push({ name: Names.APP_UPDATE })
}

/**
 * 社員区分が0もしくは存在しない場合はログイン画面
 * 社員区分が1の場合は得意先検索画面へリダイレクトする
 */
export function redirectHasNotTokcod(): void {
  const loginType = getLoginType()
  if (loginType === '1') {
    window.location.assign(window.location.origin + '/auth/logout')
    return
  }
  // default -> 独自ログイン（得意先選択）
  router.push({ name: Names.TOKUISAKI })
}
