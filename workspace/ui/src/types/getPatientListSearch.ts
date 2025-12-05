import { ResponseBase } from './http'

/**
 * 患者ID一覧画面検索 API リクエスト
 * @property limit ページ行数
 * @property offset オフセット
 * @property kanjj_id 患者ID
 * @property trk_ymd_stt 登録開始日
 * @property trk_ymd_end 登録終了日
 * @property knjjh_dlt_fg 削除済みフラグ
 */
export type GetRequest = {
  /** ページ行数 */
  limit: number
  /** オフセット */
  offset: number
  /** 患者ID */
  knjjh_id: string
  /** 登録開始日 */
  trk_ymd_stt: string
  /** 登録終了日 */
  trk_ymd_end: string
  /** 削除済みフラグ */
  knjjh_dlt_fg: string
}

/**
 * 患者ID一覧画面検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property shm_inf 患者ID情報リスト
 */
export type GetResponse = {
  /** 総件数 */
  all_su: number
  /** 開始行 */
  sta_row: number
  /** 終了行 */
  end_row: number
  /** 処方元情報リスト */
  knj_inf: Array<PatientIdInfo>
  /** 内部エラーコード */
  nb_err_cod: string
  /** エラーメッセージ */
  err_msg: string
  /** エラーレベル */
  err_level: string
} & ResponseBase

/**
 * 患者情報取得 API レスポンス
  * @property knjjh_id 患者ID 
  * @property knjjh_iryokikan_mei 医療機関名
  * @property pt_id_for_hco 院内識別番号
  * @property knjjh_initial 患者イニシャル
  * @property ishi_mei 医師名
  * @property　knjjh_sex 患者性別
  * @property knjjh_weight 患者体重
  * @property knjjh_birthday 患者生年月日
  * @property shinryoka_mei 診療科名
  * @property toyo_shoho_start_ymd 投与（処方）開始予定日
  * @property toyo_shoho_su 投与（処方）数
  * @property toyo_shoho_ryo 投与（処方）量
  * @property knjjh_dlt_fg 削除済みフラグ
  * @property trk_ymd 登録日
 */
export type PatientIdInfo = {
  /** 患者ID */
  knjjh_id: string
  /** 医療機関名 */
  knjjh_iryokikan_mei: string
  /** 院内識別番号 */
  pt_id_for_hco: string
  /** 患者イニシャル */
  knjjh_initial: string
  /** 医師名 */
  ishi_mei: string
  /** 患者性別 */
  knjjh_sex: string
  /** 患者体重 */
  knjjh_weight: string
  /** 患者生年月日 */
  knjjh_birthday: string
  /** 診療科名 */
  shinryoka_mei: string
  /** 投与（処方）開始予定日 */
  toyo_shoho_start_ymd: string
  /** 投与（処方）数 */
  toyo_shoho_su: string
  /** 投与（処方）量*/
  toyo_shoho_ryo: string
  /** 削除済みフラグ */
  knjjh_dlt_fg: string
  /** 登録日 */
  trk_ymd: string
}
