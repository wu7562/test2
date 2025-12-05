import { getFriday } from '@/util/systemTime'
import { mdiExponentBox } from '@mdi/js'

// Cookieのキー名

/**リクエストパラメーターR */
const REQUEST_PARAMETER_R = 'r'

/**リクエストパラメーターS  */
const REQUEST_PARAMETER_S = 's'

/** リクエストパラメーターn */
const REQUEST_PARAMETER_N = 'n'
/**リクエストパラメーターh */
const REQUEST_PARAMETER_H = 'h'

/**リクエストパラメーターj */
const REQUEST_PARAMETER_J = 'j'

// /** カレント企画名*/
// const KIKAKU_NAME = 'kikaku_name'

/** 認証トークン */
const Auth_Token = 'AuthToken'

/** 遷移用URL */
const MOVE_URL = 'MoveUrl'

/** 企画ID */
const KIKAKU_ID = 'kikaku_id'

/** 県コード 「01：北海道」「02：青森県」… */
const PRE_PRF_COD = 'pre_prf_cod'

/** ログアウト時に削除しないCookieのキー名 */
const NO_LOGOUT_DELETE_COOKIE = [MOVE_URL]

/** 本部フラグ 0：MSユーザ、1：本部ユーザ */
const HONBU_FLAG = 'honbu_flag'

/** ID */
const ID = 'ID'
/** 得意先コード */
const CODE = 'tok_cod'
/**ログインしたユーザーの得意先コード */
const LOGINED_USER_TOK_COD = 'logined_user_tok_cod'
/** 得意先略名 */
const SST_NUM = 'tok_sst_nm'
/** 提案曜日*/
const TEI_DAYOFWEEK = 'tei_dayofweek'
/** 社員区分 */
const SHN_KBN = 'shn_kbn'
/** 認証情報 */
const AUTH = 'AUTH'
/** CSRF対策トークン */
const XSRF_TOKEN = 'XSRF-TOKEN'
/** コラボポータルID */
const CLB_ID = 'clb_id'
/** プラットフォーム */
const PLATFORM = 'platform'
/** アプリバージョン */
const APP_VER = 'app_ver'
/** 認証種別フラグ (backend sets via Authorization-Type header): oauth2=1, database=0 */
const LOGIN_TYPE = 'type'
/** 登録用デバイストークン */
const NEW_TKN = 'new_tkn'
/** 削除用デバイストークン */
const OLD_TKN = 'old_tkn'
/** 登録済みトークン */
const REG_TKN = 'reg_tkn'
/** 保存FG */
const SAVED_FG = 'saved_fg'
/** パスワード */
const PASSWORD = 'pw'
/** ID ログイン復元用 */
const ID_SAVE = 'ID_save'
/** 未確定口座一覧ダイアログ表示FG */
const ACCT_LIST_DIALOG_FG = 'acct_list_dialog_fg'
/** 提案確認初回表示FG */
const FIRST_LOAD_FG = 'first_load_fg'
/** 発注提案のソート列 */
const HATTYU_TEIAN_SORT_HEADER = 'hattyu_teian_sort_header'
/** 返品提案のソート列 */
const HENPIN_TEIAN_SORT_HEADER = 'henpin_teian_sort_header'
/** 発注履歴のソート列 */
const HATTYU_HISTORY_SORT_HEADER = 'hattyu_history_sort_header'
/** 返品履歴のソート列 */
const HENPIN_HISTORY_SORT_HEADER = 'henpin_history_sort_header'
/** 選択した提案データ作成日 */
const TN_DT_STK_WEEK = 'tn_dt_stk_week'
/** 提案データ作成日リスト */
const TN_DT_STK_WEEK_LIST = 'tn_dt_stk_week_list'
/** 選択タブ　提案確認画面 */
const SELECTED_TAB = 'selected_tab'
/** 選択タブ　履歴詳細画面 */
const SELECTED_TAB_HISTORY = 'selected_tab_history'
/** 発注提案のINDEXバー表示情報 */
const HATTYU_TEIAN_INDEXBAR_VISIBLE = 'hattyu_teian_indexbar_visible'
/** 返品提案のINDEXバー表示情報 */
const HENPIN_TEIAN_INDEXBAR_VISIBLE = 'henpin_teian_indexbar_visible'
/** 発注履歴のINDEXバー表示情報 */
const HATTYU_HISTORY_INDEXBAR_VISIBLE = 'hattyu_history_indexbar_visible'
/** 返品履歴のINDEXバー表示情報 */
const HENPIN_HISTORY_INDEXBAR_VISIBLE = 'henpin_history_indexbar_visible'
/** 提案の準備期間かどうか 準備期間のとき1 */
const IS_READY_FOR_PROPOSAL = 'is_ready_for_proposal'
/** コラボポータル仮登録フラグ 仮登録のとき1 */
const IS_COLLABO_PROVISIONAL_REGISTRATION =
  'is_collabo_provisional_registration'
/** 所属医療機関確認画面表示区分 */
const SZK_IK_GMN_KBN = 'szk_ik_gmn_kbn'
/** 得意先名 */
const TOK_NM = 'tok_nm'
/** 提案開始予定日 */
const PROPOSAL_START_DATE = 'proposal_start_date'
/** デバイス削除を行うかどうかの判断をする */
const LOGINED = 'LOGINED'
/** 削除するCookieのキー名 */
const DELETE_COOKIE = ['ID_save', 'saved_fg', 'pw']
/** 削除しないCookieのキー名 */
const NO_DELETE_COOKIE = [
  PLATFORM,
  APP_VER,
  NEW_TKN,
  OLD_TKN,
  REG_TKN,
  SHN_KBN,
  ACCT_LIST_DIALOG_FG,
  HATTYU_TEIAN_SORT_HEADER,
  HENPIN_TEIAN_SORT_HEADER,
  HATTYU_HISTORY_SORT_HEADER,
  HENPIN_HISTORY_SORT_HEADER,
]
/** 削除しないCookieのキー名　保存FGがONの場合 */
const NO_DELETE_COOKIE_SAVED = [
  ID_SAVE,
  SAVED_FG,
  PASSWORD,
  PLATFORM,
  APP_VER,
  NEW_TKN,
  OLD_TKN,
  REG_TKN,
  SHN_KBN,
  ACCT_LIST_DIALOG_FG,
  HATTYU_TEIAN_SORT_HEADER,
  HENPIN_TEIAN_SORT_HEADER,
  HATTYU_HISTORY_SORT_HEADER,
  HENPIN_HISTORY_SORT_HEADER,
]

/**
 * Cookieを取得する。
 * @param requestparameter リクエストパラメータ
 */
export function setRequestParameterR(requestParameter: string): void {
  setValue1Day(REQUEST_PARAMETER_R, requestParameter)
}

/**
 * リクエストパラメータRを取得する。
 * @returns requestparameter リクエストパラメータ
 */
export function getRequestParameterR(): string {
  return getValue(REQUEST_PARAMETER_R)
}


/**
 * リクエストパラメータSを取得する。
 * @param requestparameter リクエストパラメータ
 */
export function setRequestParameterS(requestParameter: string): void {
  setValue1Day(REQUEST_PARAMETER_S, requestParameter)
}

/**
 * リクエストパラメータNを取得する。
 * @param requestparameter リクエストパラメータ
 */
export function setRequestParameterN(requestParameter: string): void {
  setValue1Day(REQUEST_PARAMETER_N, requestParameter)
}

/**
 * リクエストパラメータSを設定する。
 * @returns requestparameter リクエストパラメータ
 */
export function getRequestParameterS(): string {
  return getValue(REQUEST_PARAMETER_S)
}

/**
 * リクエストパラメータNを設定する。
 * @returns requestparameter リクエストパラメータ
 */
export function getRequestParameterN(): string {
  return getValue(REQUEST_PARAMETER_N)
}
/*
 * リクエストパラメータHを設定する。
 * @param requestparameter リクエストパラメータ
 */
export function setRequestParameterH(requestParameter: string): void {
  setValue1Day(REQUEST_PARAMETER_H, requestParameter)
}

/**
 * リクエストパラメータHを取得する。
 * @returns requestparameter リクエストパラメータ
 */
export function getRequestParameterH(): string {
  return getValue(REQUEST_PARAMETER_H)
}

/**
 * リクエストパラメータJを設定する。
 * @param requestparameter リクエストパラメータ
 */
export function setRequestParameterJ(requestParameter: string): void {
  setValue1Day(REQUEST_PARAMETER_J, requestParameter)
}

/**
 * リクエストパラメータJを取得する。
 * @returns requestparameter リクエストパラメータ
 */
export function getRequestParameterJ(): string {
  return getValue(REQUEST_PARAMETER_J)
}

// /**
//  * 企画名を設定する。
//  * @param kikaku_name 企画名
//  */
// export function setKikakuName(kikaku_name: string): void {
//   setValue1Day(KIKAKU_NAME, kikaku_name)
// }
// /**
//   * 企画名を取得する。
//   * @returns kikaku_name 企画名
//  */
// export function getKikakuName(): string {
//   return getValue(KIKAKU_NAME)
// }

/**
 * 本部フラグを取得する。
 * @returns honbu_flag 本部フラグ
 */
export function getHonbuFlag(): string {
  return getValue(HONBU_FLAG)
}

/**
 * MoveURLを設定する。
 * @param url MoveURL
 */
export function setMoveURL(url: string): void {
  setValue1Day(MOVE_URL, url)
}

/**
 * MoveURLを取得する。
 * @param url MoveURL
 */
export function getMoveURL(): string {
  return getValue(MOVE_URL)
}

/**
 * 企画IDを設定する
 * @param kikakuId 企画ID
 */
export function setKikakuId(kikakuId: string): void {
  setValue1Day(KIKAKU_ID, kikakuId)
}

/**
 * 企画IDを取得する
 * @returns 企画ID
 */
export function getKikakuId(): string {
  return getValue(KIKAKU_ID)
}

/**
 * IDを設定する。
 * @param id ID
 */
export function setId(id: string): void {
  setValue1Day(ID, id)
}

/**
 * IDを取得する。
 * 存在しない場合空文字を返す。
 * @returns ID
 */
export function getId(): string {
  return getValue(ID)
}

/**
 * 得意先コードを設定する
 * @param code 得意先コード
 */
export function setCode(code: string): void {
  setValue1Day(CODE, code)
}

/**
 * 得意先コードを取得する
 * @returns 得意先コード
 */
export function getCode(): string {
  return getValue(CODE)
}

/**
 * 得意先コードを削除する
 */
export function deleteCode(): void {
  deleteCookie(CODE)
}

/**
 * ログインしたユーザーの得意先コードを設定する
 * @param loginedUserTokCod ログインしたユーザーの得意先コード
 */
export function setLoginedUserTokCod(loginedUserTokCod: string): void {
  setValue1Day(LOGINED_USER_TOK_COD, loginedUserTokCod)
}

/**
 * ログインしたユーザーの得意先コードを取得する
 * @returns ログインしたユーザーの得意先コード
 */
export function getLoginedUserTokCod(): string {
  return getValue(LOGINED_USER_TOK_COD)
}

/**
 * 社員区分を設定する。
 * @param shnkbn 社員区分
 */
export function setShnkbn(shnkbn: string): void {
  setValue1Day(SHN_KBN, shnkbn)
}

/**
 * 社員区分を取得する
 * @returns 社員区分
 */
export function getShnkbn(): string {
  return getValue(SHN_KBN)
}

/**
 * お得意様判定
 * @returns お得意様かどうか
 */
export function isTok(): boolean {
  const shnKbn = getShnkbn()
  return shnKbn === '' || shnKbn === '0'
}

/**
 * 認証情報(AuthToken)を設定する。
 * @param authToken 認証情報
 */
export function setAuth(authToken: string): void {
  setValue1Day(Auth_Token, authToken)
  updateKikakuIdFromToken(authToken)
}

/**
 * 認証情報(AuthToken)を取得する
 * @returns 認証情報(AuthToken)
 */
export function getAuth(): string {
  return getValue(Auth_Token)
}

/**
 * 認証種別フラグを取得する（backend sets Cookie "type": oauth2=1, database=0）
 */
export function getLoginType(): string {
  return getValue(LOGIN_TYPE)
}

/**
 * CSRF対策トークンを取得する
 * @returns CSRF対策トークン
 */
export function getXsrfToken(): string {
  return getValue(XSRF_TOKEN)
}

/**
 * プラットフォームを取得する
 * @returns プラットフォーム情報
 */
export function getPlatform(): string {
  return getValue(PLATFORM)
}

/**
 * モバイルアプリ判定
 * @returns モバイルアプリかどうか
 * */
export function isMobileApp(): boolean {
  return isMobileAppWithParam(getPlatform())
}

/**
 * モバイルアプリ判定（引数あり）
 * @param プラットフォーム情報
 * @returns モバイルアプリかどうか
 * */
export function isMobileAppWithParam(platform: string): boolean {
  if (platform.match(/^[0-9]+$/) && platform.length == 1) {
    return true
  } else {
    return false
  }
}

/**
 * 登録用デバイストークンを取得する
 * @returns 登録用デバイストークン
 */
export function getNewTkn(): string {
  return getValue(NEW_TKN)
}

/**
 * 削除用デバイストークンを取得する
 * @returns 削除用デバイストークン
 */
export function getOldTkn(): string {
  return getValue(OLD_TKN)
}

/**
 *登録用デバイストークンを設定する
 */
export function setNewTkn(new_tkn: string): void {
  setValue1Month(NEW_TKN, new_tkn)
}

/**
 *削除用デバイストークンを設定する
 */
export function setOldTkn(old_tkn: string): void {
  setValue1Month(OLD_TKN, old_tkn)
}

/**
 * 登録済みトークンを設定する
 */
export function setRegTkn(reg_tkn: string): void {
  setValue1Month(REG_TKN, reg_tkn)
}

/**
 * 保存FGを設定する。
 * @param savedFg 保存FG
 */
export function setSavedFg(savedFg: string): void {
  setValue1Month(SAVED_FG, savedFg)
}

/**
 * 保存FGが存在する場合、trueを返す
 * 存在しない場合falseを返す。
 * @returns 真理値
 */
export function isSaved(): boolean {
  return getValue(SAVED_FG) !== '' ? true : false
}

/**
 * パスワードを設定する。
 * @param password パスワード
 */
export function setPassword(password: string): void {
  setValue1Month(PASSWORD, password)
}

/**
 * パスワードを取得する。
 * 存在しない場合空文字を返す。
 * @returns パスワード
 */
export function getPassword(): string {
  return getValue(PASSWORD)
}

/**
 * ログイン復元用　IDを設定する。
 * @param id ID
 */
export function setIdSavedFgOn(id: string): void {
  setValue1Month(ID_SAVE, id)
}

/**
 * ログイン復元用　IDを取得する。
 * 存在しない場合空文字を返す。
 * @returns ログイン復元用　ID
 */
export function getIdSavedFgOn(): string {
  return getValue(ID_SAVE)
}

/**
 * 未確定口座一覧表示FGを設定する。
 * @param viewFg 未確定口座一覧表示FG
 */
export function setAcctListDialogFg(viewFg: string): void {
  setValue(ACCT_LIST_DIALOG_FG, viewFg, getFriday().toUTCString())
}

/**
 * 未確定口座一覧表示FGを取得する。
 * 存在しない場合空文字を返す。
 * @returns 未確定口座一覧表示FG
 */
export function isAcctListDialogFg(): boolean {
  return getValue(ACCT_LIST_DIALOG_FG) !== '' ? true : false
}

/**
 * 保存FGのCookieを削除する
 */
export function deleteSaveFgCookies(): void {
  getCookieArray().forEach((element) => {
    const key = element.split('=')[0]
    if (DELETE_COOKIE.includes(key)) {
      deleteCookie(key)
    }
  })
}

/**
 * 提案確認初回表示FGを設定する。
 * 提案確認再表示時に未確定口座一覧ダイアログを表示しないため
 * @param viewFg 提案確認初回表示FG
 */
export function setFirstLoadFg(viewFg: string): void {
  setValue(FIRST_LOAD_FG, viewFg, '')
}

/**
 * 提案確認初回表示FGを取得する。
 * 存在する場合true、存在しない場合falseを返す。
 * @returns 提案確認初回表示FG
 */
export function isFirstLoadFg(): boolean {
  return getValue(FIRST_LOAD_FG) !== '' ? true : false
}

/**
 * ヘッダのソート情報を保存する
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @param headerKey　ヘッダのkeyの値
 */
export function setTeianSortHeader(
  hattyuFg: boolean,
  historyFg: boolean,
  headerKey: string
) {
  let key_name = getTeianSortKeyName(hattyuFg, historyFg)
  setValue1Day(key_name, headerKey)
}

/**
 * ヘッダのソート情報を取得する
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns ヘッダのkeyの値
 */
export function getTeianSortHeader(
  hattyuFg: boolean,
  historyFg: boolean
): string {
  let key_name = getTeianSortKeyName(hattyuFg, historyFg)
  return getValue(key_name)
}

/**
 * 発注フラグ・履歴フラグから該当するソートCookieのkeyを取得する。
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns Cookieのkey
 */
function getTeianSortKeyName(hattyuFg: boolean, historyFg: boolean): string {
  let key_name = ''
  if (hattyuFg && historyFg) {
    key_name = HATTYU_HISTORY_SORT_HEADER
  } else if (!hattyuFg && historyFg) {
    key_name = HENPIN_HISTORY_SORT_HEADER
  } else if (hattyuFg && !historyFg) {
    key_name = HATTYU_TEIAN_SORT_HEADER
  } else {
    key_name = HENPIN_TEIAN_SORT_HEADER
  }
  return key_name
}

/**
 * 履歴詳細画面へのパラメータ　提案データ作成日　設定
 * @param tnDtStkWeek 選択した提案データ作成日
 */
export function setTnDtStkWeek(tnDtStkWeek: string): void {
  setValue(TN_DT_STK_WEEK, tnDtStkWeek, '')
}

/**
 * 履歴詳細画面へのパラメータ　提案データ作成日を取得する
 * 存在しない場合空文字を返す。
 * @returns 選択した提案データ作成日
 */
export function getTnDtStkWeek(): string {
  return getValue(TN_DT_STK_WEEK)
}

/**
 * 履歴詳細画面へのパラメータ　提案データ作成日リスト　設定
 * @param tnDtStkWeek 提案データ作成日リスト
 */
export function setTnDtStkWeekList(tnDtStkWeekList: string): void {
  setValue(TN_DT_STK_WEEK_LIST, tnDtStkWeekList, '')
}

/**
 * 履歴詳細画面へのパラメータ　提案データ作成日リストを取得する
 * 存在しない場合空文字を返す。
 * @returns 提案データ作成日リスト
 */
export function getTnDtStkWeekList(): string {
  return getValue(TN_DT_STK_WEEK_LIST)
}

/**
 * コラボポータルIDを取得する。
 * 存在しない場合空文字を返す。
 * @returns コラボポータルID
 */
export function getClbId(): string {
  return getValue(CLB_ID)
}

/**
 * コラボポータルIDを設定する。
 * @param clbId コラボポータルID
 */
export function setClbId(clbId: string): void {
  setValue(CLB_ID, clbId, '')
}

/**
 * 提案準備期間のCookieを取得する
 * @returns
 */
export function getIsReadyForProposal(): string {
  return getValue(IS_READY_FOR_PROPOSAL)
}

/**
 * 提案準備期間のCookieを設定する
 * @param value 設定する値
 */
export function setIsReadyForProposal(value: string): void {
  setValue(IS_READY_FOR_PROPOSAL, value, '')
}

/**
 * 得意先略名を取得する
 * @returns 得意先略名
 */
export function getCodeName(): string {
  return getValue(SST_NUM)
}

/**
 * 得意先略名を設定する
 * @param value 設定する値
 */
export function setCodeName(value: string): void {
  setValue(SST_NUM, value, '')
}

/**
 * 提案曜日を取得する
 * @returns 提案曜日
 */
export function getTeiDayOfWeek(): string {
  return getValue(TEI_DAYOFWEEK)
}

/**
 * 提案曜日を設定する
 * @param value 設定する値
 */
export function setTeiDayOfWeek(value: string): void {
  setValue(TEI_DAYOFWEEK, value, '')
}

/**
 * コラボポータル仮登録フラグを設定する
 * @param value 設定する値
 */
export function setProvisionalRegistration(value: string): void {
  setValue(IS_COLLABO_PROVISIONAL_REGISTRATION, value, '')
}

/**
 * コラボポータル仮登録フラグを取得する
 * @param value コラボポータル仮登録フラグ
 */
export function getProvisionalRegistration(): string {
  return getValue(IS_COLLABO_PROVISIONAL_REGISTRATION)
}


export type AuthTokenPayload = {
  role?: number | string
  token_type?: string
  tokenType?: string
  [key: string]: unknown
}

export type LoginTenant = 'local' | 'collabo' | 'unknown'

const TOKEN_TYPE_TENANT_MAP: Record<string, LoginTenant> = {
  'collabo-user-token-generator': 'collabo',
  'epl-user-token-generator': 'local',
}

/**
 * 認証情報(AuthToken)のroleを取得する
 * @returns role(取得できない場合は0)
 */
export function getAuthRole(): number {
  const payload = decodeAuthTokenPayload()
  if (!payload || payload.role === undefined || payload.role === null) {
    return 0
  }
  return Number(payload.role) || 0
}

export function getAuthLoginTenant(): LoginTenant {
  const payload = decodeAuthTokenPayload()
  if (!payload) {
    return 'unknown'
  }
  const tokenType = String(
    payload.token_type ?? payload.tokenType ?? ''
  ).trim()
  return TOKEN_TYPE_TENANT_MAP[tokenType] ?? 'unknown'
}

export function getAuthTokenPayload(): AuthTokenPayload | null {
  return decodeAuthTokenPayload()
}
/**
 * AuthTokenのペイロードをデコードする
 * @returns ペイロード(JSON) / 取得できない場合はnull
 */
function decodeAuthTokenPayload(): AuthTokenPayload | null {
  return decodePayloadFromToken(getAuth())
}

function decodePayloadFromToken(
  token?: string | null
): AuthTokenPayload | null {
  if (!token) {
    return null
  }

  const parts = token.split('.')
  if (parts.length < 2) {
    return null
  }

  try {
    let base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/')
    const pad = base64.length % 4
    if (pad > 0) {
      base64 = base64 + '='.repeat(4 - pad)
    }

    const decoded = atob(base64)
    const json = decodeURIComponent(
      decoded
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(json) as AuthTokenPayload
  } catch (error) {
    console.error('Failed to decode AuthToken payload', error)
    return null
  }
}

function resolvePrimaryProjectId(payload: AuthTokenPayload | null): string {
  if (!payload) {
    return ''
  }
  const source =
    payload.projectId ??
    (payload as { projectID?: unknown }).projectID ??
    (payload as { kikakuId?: unknown }).kikakuId ??
    (payload as { kikakuID?: unknown }).kikakuID
  if (source === undefined || source === null) {
    return ''
  }
  if (Array.isArray(source)) {
    const first = source.find((item) => !!item)
    return first ? String(first) : ''
  }
  const text = String(source)
  if (!text) {
    return ''
  }
  const [head] = text.split(',')
  return head?.trim() ?? ''
}

function updateKikakuIdFromToken(token: string): void {
  const primaryId = resolvePrimaryProjectId(decodePayloadFromToken(token))
  if (primaryId) {
    setKikakuId(primaryId)
  } else {
    deleteCookie(KIKAKU_ID)
  }
}



/**
 *　提案準備期間かどうかを返す。
 * @returns 提案準備期間の場合true
 */
export function isReadyForProposal(): boolean {
  return getIsReadyForProposal() === '0'
}

/**
 * 提案データ作成日、提案データ作成日リストを削除する
 */
export function deleteTnDtStkWeek(): void {
  deleteCookie(TN_DT_STK_WEEK)
  deleteCookie(TN_DT_STK_WEEK_LIST)
}

/**
 * 選択タブ情報を保存する
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @param headerKey　ヘッダのkeyの値
 */
export function setSelectedTab(historyFg: boolean, headerKey: string) {
  let key_name = getSelectedTabKeyName(historyFg)
  setValue1Day(key_name, headerKey)
}

/**
 * 選択タブ情報を取得する
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns ヘッダのkeyの値
 */
export function getSelectedTab(historyFg: boolean): string {
  let key_name = getSelectedTabKeyName(historyFg)
  return getValue(key_name)
}

/**
 * 履歴フラグから該当する選択タブCookieのkeyを取得する。
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns Cookieのkey
 */
function getSelectedTabKeyName(historyFg: boolean): string {
  let key_name = ''
  if (historyFg) {
    key_name = SELECTED_TAB_HISTORY
  } else {
    key_name = SELECTED_TAB
  }
  return key_name
}

/**
 * Indexバー表示情報を保存する
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @param headerKey　ヘッダのkeyの値
 */
export function setindexbarVisible(
  hattyuFg: boolean,
  historyFg: boolean,
  headerKey: string
) {
  let key_name = getindexbarVisibleKeyName(hattyuFg, historyFg)
  setValue1Day(key_name, headerKey)
}

/**
 * Indexバー表示情報を取得する
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns true or false
 */
export function getindexbarVisible(
  hattyuFg: boolean,
  historyFg: boolean
): boolean {
  let key_name = getindexbarVisibleKeyName(hattyuFg, historyFg)
  return getValue(key_name) === '' ? false : true
}

/**
 * 発注フラグ・履歴フラグから該当するIndexバー表示情報Cookieのkeyを取得する。
 * @param hattyuFg 発注かどうか(発注のときtrue)
 * @param historyFg 履歴表示かどうか(履歴表示の時true)
 * @returns Cookieのkey
 */
function getindexbarVisibleKeyName(
  hattyuFg: boolean,
  historyFg: boolean
): string {
  let key_name = ''
  if (hattyuFg && historyFg) {
    key_name = HATTYU_HISTORY_INDEXBAR_VISIBLE
  } else if (!hattyuFg && historyFg) {
    key_name = HENPIN_HISTORY_INDEXBAR_VISIBLE
  } else if (hattyuFg && !historyFg) {
    key_name = HATTYU_TEIAN_INDEXBAR_VISIBLE
  } else {
    key_name = HENPIN_TEIAN_INDEXBAR_VISIBLE
  }
  return key_name
}

/**
 * 所属医療機関確認画面の表示区分を設定する。
 * @param szk_ik_gmn_kbn 所属医療機関確認画面の表示区分
 */
export function setSzkIkGmnKbn(szk_ik_gmn_kbn: string): void {
  setValue1Day(SZK_IK_GMN_KBN, szk_ik_gmn_kbn)
}

/**
 * 所属医療機関確認画面の表示区分を取得する。
 * 存在しない場合空文字を返す。
 * @returns 所属医療機関確認画面の表示区分
 */
export function getSzkIkGmnKbn(): string {
  return getValue(SZK_IK_GMN_KBN)
}

/**
 * 所属医療機関確認画面の表示区分を削除する。
 */
export function deleteSzkIkGmnKbn(): void {
  deleteCookie(SZK_IK_GMN_KBN)
}

/**
 * 得意先名をURLエンコードして設定する。
 * @param tok_nm 得意先名
 */
export function setTokNm(tok_nm: string): void {
  setValue1Day(TOK_NM, encodeURIComponent(tok_nm))
}

/**
 * 得意先名を取得する。
 * 存在しない場合空文字を返す。
 * @returns 得意先名
 */
export function getTokNm(): string {
  return getValue(TOK_NM)
}

/**
 * 得意先コードを削除する
 */
export function deleteTokNm(): void {
  deleteCookie(TOK_NM)
}

/**
 * 提案開始予定日を取得する
 */
export function getProposalStartDate(): string {
  return getValue(PROPOSAL_START_DATE)
}

/**
 * ログイン後かどうかを取得する
 * @returns ログイン後かどうか
 */
export function isLogined(): boolean {
  return getValue(LOGINED) === '1'
}

/**
 * LOGINEDを削除する
 */
export function deleteLogined(): void {
  deleteCookie(LOGINED)
}

/**
 * プラットフォーム区分、登録用デバイストークン、削除用デバイストークン、登録済みトークン、得意先コード以外のCookieを削除する
 */
export function deleteCookies(): void {
  getCookieArray().forEach((element) => {
    const key = element.split('=')[0]
    if (!NO_DELETE_COOKIE.includes(key)) {
      deleteCookie(key)
    }
  })
}

/**
 * ログイン復元用ID,パスワード,保存状態,プラットフォーム区分、登録用デバイストークン、削除用デバイストークン、登録済みトークン、得意先コード以外のCookieを削除する
 */
export function deleteCookiesSaved(): void {
  getCookieArray().forEach((element) => {
    const key = element.split('=')[0]
    if (!NO_DELETE_COOKIE_SAVED.includes(key)) {
      deleteCookie(key)
    }
  })
}

/**
 * ログアウト時のCookie削除処理
 */
export function deleteCookiesWhenLogout(): void {
  // if (isSaved()) {
  //   deleteCookiesSaved()
  // } else {
  //   deleteCookies()
  // }
  getCookieArray().forEach((element) => {
    const key = element.split('=')[0]
    if (!NO_LOGOUT_DELETE_COOKIE.includes(key)) {
      deleteCookie(key)
    }
  })
}
// #region 汎用関数

// #region Cookie取得

/**
 * 指定されたkeyの値を返す。存在しない場合は空文字を返す。
 * @param key 取得したいCookieのkey
 * @returns 取得したいCookieのkeyの値
 */
export function getValue(key: string): string {
  let value = getCookieArray().find((cookie) => {
    return cookie.startsWith(`${key}=`)
  })
  value = value !== undefined ? value.split('=')[1] : ''
  return value
}

/**
 * Cookieをkey毎に分割した配列を取得する
 * @returns Cookieの登録key-value配列
 */
function getCookieArray(): string[] {
  return document.cookie.replace(/\s+/g, '').split(';')
}

// #endregion

// #region Cookie設定

/**
 * Cookie設定（有効期限1日）
 * @param key Cookieのkey
 * @param value Cookieのvalue
 */
function setValue1Day(key: string, value: string): void {
  const expireDate: Date = new Date()
  expireDate.setDate(expireDate.getDate() + 1)
  setValueByDate(key, value, expireDate)
}

/**
 * Cookie設定（有効期限1ヶ月）
 * @param key Cookieのkey
 * @param value Cookieのvalue
 */
function setValue1Month(key: string, value: string): void {
  const expireDate: Date = new Date()
  expireDate.setMonth(expireDate.getMonth() + 1)
  setValueByDate(key, value, expireDate)
}

/**
 * Cookie設定
 * @param key Cookieのkey
 * @param value Cookieのvalue
 * @param expireDate Cookieの有効期限(Date型)
 */
function setValueByDate(key: string, value: string, expireDate: Date): void {
  setValue(key, value, expireDate.toUTCString())
}

/**
 * Cookie設定
 * @param key Cookieのkey
 * @param value Cookieのvalue
 * @param expireDate Cookieの有効期限
 */
function setValue(key: string, value: string, expireDate: string): void {
  document.cookie = `${key}=${value};expires=${expireDate};path=/;secure=true;SameSite=Strict; `
}

// #endregion

// #region Cookie削除

/**
 * 指定されたkeyのCookieを削除する。
 * @param key 取得したいCookieのkey
 */
function deleteCookie(key: string): void {
  document.cookie = `${key}=;max-age=0 `
}
/**
 * 県コードを設定する。（有効期限30日）
 * @param prePrfCod 県コード
 */
export function setPrePrfCod(prePrfCod: string): void {
  setValueWithExpireDays(PRE_PRF_COD, prePrfCod, 30)
}

/**
 * 県コードを取得する。
 * @returns prePrfCod 県コード
 */
export function getPrePrfCod(): string {
  return getValue(PRE_PRF_COD)
}

/**
 * 県コードを削除する。
 * @returns prePrfCod 県コード
 */
export function deletePrePrfCod() {
  deleteCookie(PRE_PRF_COD)
}

/**
 * Cookie設定（有効期限日数指定）
 * @param key Cookieのkey
 * @param value Cookieのvalue
 * @param days 有効期限日数
 */
function setValueWithExpireDays(
  key: string,
  value: string,
  days: number
): void {
  const expireDate: Date = new Date()
  expireDate.setDate(expireDate.getDate() + days)
  setValueByDate(key, value, expireDate)
}

// #endregion

// #endregion
