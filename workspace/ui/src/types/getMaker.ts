import { ResponseBase } from './http'

/**
 * メーカー名一覧取得 API リクエスト
 * @property mak_id 会社No
 */
export type GetRequest = { [key: string]: never }

/**
 * メーカー名一覧取得 API レスポンス
 * @property　MakerInfo　メーカー情報
 */
export type GetResponse = {
  lst_maker_inf: Array<MakerInfo>
} & ResponseBase

/**
 * メーカー名一覧取得 API 明細レスポンス
 * @property　mak_id　メーカーID
 * @property　mak_nm　メーカー名
 */
export type MakerInfo = {
  mak_id: string
  mak_nm: string
}
