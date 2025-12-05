import { ResponseBase } from './http'

/**
 * 得意先担当者一覧取得 API リクエスト
 * @property ka_cod 課No.
 */
export type GetRequest = {
  ka_cod: string
}

/**
 * 得意先担当者一覧取得 API レスポンス
 * @property lst_tts_inf 得意先担当者情報
 */
export type GetResponse = {
  lst_tts_inf: Array<TantousyaInfo>
} & ResponseBase

/**
 * 得意先担当者情報
 * @property tts_no 得意先担当者No.
 * @property tts_nm 得意先担当者名
 */
export type TantousyaInfo = {
  tts_no: string
  tts_nm: string
}
