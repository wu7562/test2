import { ResponseBase } from './http'

/**
 * 納品可否明細(納品可否依頼入力)前回納品表示 API リクエスト
 * @property kanja_id 患者ID
 * @property kikaku_id 企画ID
 * @property tokui_cod 得意先コード
 * @property syoho_cod 処方元医療機関DCFコード
 */
export type GetRequest = {
  /** 患者ID */
  kanja_id: string
  /** 企画ID */
  kikaku_id: string
  /** 得意先コード */
  tokui_cod: string
  /** 処方元医療機関DCFコード */
  syoho_cod: string
}

/**
 * 納品可否明細(納品可否依頼入力)前回納品表示 API レスポンス
 * @property kanja_id 患者ID
 * @property status 納品回数ステータス
 */
export type GetResponse = {
  /** 患者ID */
  kanja_id: string
  /** 納品回数ステータス */
  status:string
} & ResponseBase