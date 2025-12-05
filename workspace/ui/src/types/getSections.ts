import { ResponseBase } from './http'

/**
 * 課一覧取得 API リクエスト
 * @property ksh_cod 会社No.
 * @property bu_cod 部No.
 * @property stn_cod 支店No.
 */
export type GetRequest = {
  ksh_cod: string
  bu_cod: string
  stn_cod: string
}

/**
 * 課一覧取得 API レスポンス
 * @property lst_ka_inf 課情報
 */
export type GetResponse = {
  lst_ka_inf: Array<KaInfo>
} & ResponseBase

/**
 * 課情報
 * @property ka_cod 課No.
 * @property ka_nm 課名
 */
export type KaInfo = {
  ka_cod: string
  ka_nm: string
}
