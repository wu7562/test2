import { ResponseBase } from './http'

/**
 * 入力可否制御取得 API リクエスト
 * @property gamenId 画面ID
 * @property kikakuId 企画ID
 */
export type GetRequest = {
  gamenId: string
  kikakuId: string
}

/**
 * 入力可否制御取得 API レスポンス
 * @property inputControlList  入力制御リスト
 */
export type GetResponse = {
  /** 入力制御リスト */
  inputControlList: Array<InputControlInfo>
} & ResponseBase

/**
 * 入力制御情報
 * @property komokuId 項目ID
 * @property inputEnabled 入力可否
 */
export type InputControlInfo = {
  /** 項目ID */
  komokuId: string
  /** 入力可否 */
  inputEnabled: boolean
}
