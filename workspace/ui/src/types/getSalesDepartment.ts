import { ResponseBase } from './http'

/**
 * 営業部一覧取得 API リクエスト
 * @property ksh_no 会社No
 */
export type GetRequest = {
  ksh_no: string
}

/**
 * 営業部一覧取得 API レスポンス
 * @property　BuInfo　営業部情報
 */
export type GetResponse = {
  lst_bu_inf: Array<BuInfo>
} & ResponseBase

/**
 * 営業部一覧取得 API 明細レスポンス
 * @property　bu_no　部No
 * @property　bu_nm　部名
 */
export type BuInfo = {
  bu_no: string
  bu_nm: string
}
