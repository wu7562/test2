import { ResponseBase } from './http'

/**
 * SP注文入力画面検索 API リクエスト
 * @property requestparameter  リクエストパラメーター
 */
export type GetRequest = {
  requestparameter: string
}

/**
 * SP注文入力画面検索 API レスポンス
 * @property i_sp_chumon_id SP注文ID
 * @property i_knjjh_id 患者ID
 * @property i_kikaku_id 企画ID
 * @property i_shoho_moto_shisetsu_name 医療機関名
 * @property i_shoho_moto_dcf_cod 施設DCFコード
 * @property i_dr 主治医
 * @property i_dr_dcf_cod 医師DCFコード
 * @property i_yakuzai_jan_code 薬剤JANコード
 * @property i_suryo 数量
 * @property i_kikaku_yoryo 規格/容量
 * @property i_kibo_shoho_yotei_ymd 希望処方予定日
 * @property i_nohin_yotei_ymd 納品予定日
 * @property i_toyo_yotei_ymd 投与予定日
 * @property i_toyo_vial_count 注文Vial数
 * @property i_kibo_nohin_ymd 希望納品日
 * @property i_tanto_chan_no 担当薬局（CHAN№）
 * @property i_sp_chumon_status SP注文ステータス
 * @property i_honin_kahi_handan_kekka 納品可否判断結果
 * @property i_email_send_status メール送信ステータス
 * @property i_knjjh_trk_ymd SP注文登録年月日
 * @property i_knjjh_hnk_ymd SP注文変更年月日
 * @property i_knjjh_hnk_ymd SP注文削除年月日
 */
export type GetResponse = {
  /** SP注文ID */
  i_sp_chumon_id: string
  /** 患者ID */
  i_knjjh_id: string
  /** 企画ID */
  i_kikaku_id: string
  /** 医療機関名 */
  i_shoho_moto_shisetsu_name: string
  /** 施設DCFコード */
  i_shoho_moto_dcf_cod: string
  /** 主治医 */
  i_dr: string
  /** 医師DCFコード */
  i_dr_dcf_cod: string
  /** 薬剤JANコード */
  i_yakuzai_jan_code: string
  /** 数量 */
  i_suryo: string
  /** 規格/容量 */
  i_kikaku_yoryo: string
  /** 希望処方予定日 */
  i_kibo_shoho_yotei_ymd: string
  /** 納品予定日 */
  i_nohin_yotei_ymd: string
  /** 投与予定日 */
  i_toyo_yotei_ymd: string
  /** 注文Vial数 */
  i_toyo_vial_count: string
  /** 希望納品日 */
  i_kibo_nohin_ymd: string
  /** 担当薬局（CHAN№） */
  i_tanto_chan_no: string
  /** 投与日数 */
  i_toyo_nissu: string
  /** 納品先得意先コード */
  i_nohin_tokui_cod: string
  /** 納品先名 */
  i_nohin_name: string
  /** スズケン支店名・担当者名 */
  i_suzuken_name: string
  /** FAX番号 */
  i_fax_no: string
  /** 備考1 */
  i_biko_1: string
  /** 備考2 */
  i_biko_2: string
  /** 備考3 */
  i_biko_3: string
  /** 備考4 */
  i_biko_4: string
  /** 備考5 */
  i_biko_5: string
  /** SP注文ステータス */
  i_sp_chumon_status: string
  /** 納品可否判断結果 */
  i_honin_kahi_handan_kekka: string
  /** メール送信ステータス */
  i_email_send_status: string
  /** SP注文登録年月日 */
  i_knjjh_trk_ymd: string
  /** SP注文変更年月日 */
  i_knjjh_hnk_ymd: string
  /** SP注文削除年月日 */
  i_knjjh_hsh_ymd: string
} & ResponseBase
