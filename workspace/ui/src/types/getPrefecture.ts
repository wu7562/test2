import { ResponseBase } from './http'

/**
 * 都道府県名一覧取得 API リクエスト
 */
export type GetRequest = {
}

/**
 * 都道府県名一覧取得 API レスポンス
 * @property prf_inf 都道府県情報
 */
export type GetResponse = {
  prf_inf: Array<PrefectureInfo>
} & ResponseBase

/** 都道府県名情報
 * @property prf_cod 都道府県コード
 * @property prf_nm 都道府県名
 */
export type PrefectureInfo = {
  prf_cod: string
  prf_nm: string
}