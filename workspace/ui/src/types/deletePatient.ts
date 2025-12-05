import { ResponseBase } from './http'

/**
 * 患者情報削除 API リクエスト
 * @property knjjh_id  患者ID
 */
export type PostRequest = {
  /** 患者ID */
  knjjh_id: string
}

/**
 * 施設情報更新 API レスポンス
 */
export type PostResponse = ResponseBase
