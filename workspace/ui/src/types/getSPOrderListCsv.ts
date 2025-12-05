import { ResponseBase } from './http'

/**
 * SP注文一覧画面検索 API リクエスト
 * @property kanj_id 患者ID
 * @property mak_nm メーカー名
 * @property medicine_nm 薬剤名
 * @property nohin_pos 納品可否
 * @property reg_date_st 登録開始日
 * @property reg_date_ed 登録終了日
 */
export type GetRequest = {
  /** 患者ID */
  kanj_id: string
  /** 企画ID */
  kikaku_id: string
  /** メール送信ステータス */
  mail_send_st: string
  /** 納品可否 */
  nohin_pos: string
  /** 希望処方予定開始日 */
  kibo_shoho_date_st: string
  /** 希望処方予定終了日 */
  kibo_shoho_date_ed: string
}

/**
 * SP注文一覧画面検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property spo_inf SP注文情報リスト
 */
export type GetResponse = {
  /** SP注文情報リスト */
  spo_inf: string
} & ResponseBase
