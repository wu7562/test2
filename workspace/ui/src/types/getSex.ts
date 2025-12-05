import { ResponseBase } from './http'

/**
 * 性別一覧取得 API リクエスト
 */
export type GetRequest = { [key: string]: never }

/**
 * 性別一覧取得 API レスポンス
 * @property lst_sex_inf 性別情報リスト
 */
export type GetResponse = {
  lst_sex_inf: Array<SexInfo>
} & ResponseBase

/**
 * 性別情報
 * @property sex_cod 性別値
 * @property kanja_sex 性別
 */
export type SexInfo = {
  sex_cod: string
  kanja_sex: string
}
