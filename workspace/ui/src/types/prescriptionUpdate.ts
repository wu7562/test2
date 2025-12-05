import { ResponseBase } from './http'

/**
 * 処方元医療機関情報更新 API リクエスト
 * @property requestparameter  リクエストパラメーター
 * @property pre_stat_flg  状態
 * @property pre_dcf_cod  DCFコード
 * @property pre_nm  正式施設名
 * @property pre_ryk_nm  略式施設名
 * @property pre_cod  処方元不明コード
 * @property pre_ryu  不明理由
 * @property pre_dp  診療科
 * @property pre_dp_cod  診療科不明コード
 * @property pre_mr_ren  MR連絡事項
 */
export type PostRequest = {
    requestparameter: string
    pre_stat_flg: number
    pre_dcf_cod: string
    pre_nm: string
    pre_ryk_nm: string
    pre_cod: number
    pre_ryu: string
    pre_dp: string
    pre_dp_cod: number
    pre_mr_ren: string
}

/**
 * 処方元医療機関情報更新 API レスポンス
 */
export type PostResponse = ResponseBase
