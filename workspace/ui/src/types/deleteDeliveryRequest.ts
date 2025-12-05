import { ResponseBase } from './http'

/**
 * 納品可否削除 API リクエスト
 * @property nohinkahi_joho_id  納品可否判断情報内部ID
 */
export type PostRequest = {
  nohinkahi_joho_id: string
}

/**
 * 納品可否削除 API レスポンス
 */
export type PostResponse = ResponseBase
