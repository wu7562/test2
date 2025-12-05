import { ResponseBase } from './http'

/**
 * SP症例一覧画面検索 API リクエスト
 * @property kanj_id 患者ID
 * @property mak_nm メーカー名
 * @property medicine_nm 薬剤名
 * @property reg_date_st 登録開始日
 * @property reg_date_ed 登録終了日
 */
export type GetRequest = {
  /** 患者ID */
  kanj_id: string
  /** メーカー名 */
  mak_nm: string
  /** 薬剤名 */
  medicine_nm: string
  /** 登録開始日 */
  reg_date_st: string
  /** 登録終了日 */
  reg_date_ed: string
}

/**
 * SP注文一覧画面検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property sph_inf SP症例情報リスト
 */
export type GetResponse = {
  /** SP症例情報リスト */
  sph_inf: string
} & ResponseBase
