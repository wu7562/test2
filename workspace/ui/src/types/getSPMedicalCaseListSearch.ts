import { ResponseBase } from './http'

/**
 * SP症例一覧画面検索 API リクエスト
 * @property limit ページ行数
 * @property offset オフセット
 * @property kanj_id 患者ID
 * @property mak_cd メーカーコード
 * @property medicine_cd 薬剤コード
 * @property reg_date_st 登録開始日
 * @property reg_date_ed 登録終了日
 */
export type GetRequest = {
  /** ページ行数 */
  limit: number
  /** オフセット */
  offset: number
  /** 患者ID */
  kanj_id: string
  /** メーカーコード */
  mak_cd: string
  /** 薬剤コード */
  medicine_cd: string
  /** 登録開始日 */
  reg_date_st: string
  /** 登録終了日 */
  reg_date_ed: string
}

/**
 * SP症例一覧画面検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property sph_inf SP症例情報リスト
 */
export type GetResponse = {
  /** 総件数 */
  all_su: number
  /** 開始行 */
  sta_row: number
  /** 終了行 */
  end_row: number
  /** SP注文情報リスト */
  sph_inf: Array<SPMedicalCaseInfo>
} & ResponseBase

/**
 * SP症例情報
 * @property i_dpy_bno 伝票部No.
 * @property i_dpy_kno_gb 伝票課No.(外部)
 * @property i_dpy_no 伝票No.
 * @property i_dpy_lno 伝票行No.
 * @property i_uriage_ymd 売上計上月日
 * @property i_knjjh_id 患者ID
 * @property i_maker_id メーカーID
 * @property i_toyo_count 投与回数
 * @property i_toyo_ymd 投与日
 * @property i_toyo_vial_count 投与Vial数
 * @property i_next_toyo_ymd 次回投与予定日
 * @property i_shoho_days 処方日数
 * @property i_shohosen_ukewatashi_ymd 処方箋受渡日
 * @property i_spnohin_his_status SP履歴ステータス
 * @property i_email_send_status メール送信ステータス
 * @property i_spnohin_his_trk_ymd SP納品履歴登録年月日
 * @property i_spnohin_his_hnk_ymd SP納品履歴変更年月日
 * @property i_spnohin_his_hnk_ymd SP納品履歴削除年月日
 */
export type SPMedicalCaseInfo = {
  /** 伝票部No. */
  i_dpy_bno: string
  /** 伝票課No.(外部) */
  i_dpy_kno_gb: string
  /** 伝票No. */
  i_dpy_no: string
  /** 伝票行No. */
  i_dpy_lno: string
  /** 売上計上月日 */
  i_uriage_ymd: string
  /** 患者ID */
  i_knjjh_id: string
  /** メーカーID */
  i_maker_id: string
  /** 投与回数 */
  i_toyo_count: string
  /** 投与日 */
  i_toyo_ymd: string
  /** 投与Vial数 */
  i_toyo_vial_count: string
  /** 次回投与予定日 */
  i_next_toyo_ymd: string
  /** 処方日数 */
  i_shoho_days: string
  /** 処方箋受渡日 */
  i_shohosen_ukewatashi_ymd: string
  /** SP履歴ステータス */
  i_spnohin_his_status: string
  /** メール送信ステータス */
  i_email_send_status: string
  /** SP納品履歴登録年月日 */
  i_spnohin_his_trk_ymd: string
  /** SP納品履歴変更年月日 */
  i_spnohin_his_hnk_ymd: string
  /** SP納品履歴削除年月日 */
  i_spnohin_his_hsh_ymd: string
}
