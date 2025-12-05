import { ResponseBase } from './http'

/**
 * ログインメッセージ API リクエスト
 * @property now_date - 当日日付
 */
export type GetRequest = {
  now_date: string
}

/**
 * ログインメッセージ API レスポンス
 * @property msg_inf - メッセージ情報
 */
export type GetResponse = {
  msg_inf: msg_inf[]
} & ResponseBase

/**
 * メッセージ情報
 * @property msg_niy - 内容
 */
export type msg_inf = {
  msg_niy: string
}
