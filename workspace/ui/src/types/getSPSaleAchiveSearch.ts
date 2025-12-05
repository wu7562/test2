import { ResponseBase } from './http'

/**
 * 返品/取消入力画面検索 API リクエスト
 * @property requestparameter  リクエストパラメーター
 */
export type GetRequest = {
  requestparameter: string
}

/**
 * 返品/取消入力画面検索 API レスポンス
 * @property i_dpy_bno 伝票部No.
 * @property i_dpy_kNo_gb 伝票課No.(外部)
 * @property i_dpy_no 伝票No.
 * @property i_dpy_lno 伝票行No.
 * @property i_uriage_ymd 売上計上月日
 * @property i_knjjh_id 患者ID
 * @property i_knjjh_inp_ymd 患者ID入力日
 * @property i_yakuzai_nm 薬剤名
 * @property i_kikaku_yoryo 規格/容量
 * @property i_suryo 数量
 * @property i_nohin_yotei_ymd 納品予定日
 * @property i_nohin_ymd 納品日
 * @property i_ope_select 操作選択
 * @property i_all_return 全返品
 * @property i_ret_suryo 返品数量
 * @property i_ret_reason 返品理由
 * @property i_all_cancel 全取消
 * @property i_ccl_suryo 取消数量
 * @property i_ccl_reason 取消理由
 */
export type GetResponse = {
  /** 伝票部No. */
  i_dpy_bno: string
  /** 伝票課No.(外部) */
  i_dpy_kNo_gb: string
  /** 伝票No. */
  i_dpy_no: string
  /** 伝票行No. */
  i_dpy_lno: string
  /** 売上計上月日 */
  i_uriage_ymd: string
  /** 患者ID */
  i_knjjh_id: string
  /** 患者ID入力日 */
  i_knjjh_inp_ymd: string
  /** 薬剤名 */
  i_yakuzai_nm: string
  /** 規格/容量 */
  i_kikaku_yoryo: string
  /** 数量 */
  i_suryo: string
  /** 納品予定日 */
  i_nohin_yotei_ymd: string
  /** 納品日 */
  i_nohin_ymd: string
  /** 操作選択 */
  i_ope_select: string
  /** 全返品 */
  i_all_return: string
  /** 返品数量 */
  i_ret_suryo: string
  /** 返品理由 */
  i_ret_reason: string
  /** 全取消 */
  i_all_cancel: string
  /** 取消数量 */
  i_ccl_suryo: string
  /** 取消理由 */
  i_ccl_reason: string
} & ResponseBase
