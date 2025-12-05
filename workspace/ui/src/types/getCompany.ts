import { ResponseBase } from './http'

/**
 * 会社一覧取得 API リクエスト
 */
export type GetRequest = { [key: string]: never }

/**
 * 会社一覧取得 API レスポンス
 * @property kaishaInfo  会社情報
 */
export type GetResponse = {
  lst_ksh_inf: Array<kaishaInfo>
} & ResponseBase

/**
 * 会社一覧取得 API レスポンス
 * @property ksh_no  会社No
 * @property ksh_nm  会社名
 */
export type kaishaInfo = {
  ksh_no: string
  ksh_nm: string
}
