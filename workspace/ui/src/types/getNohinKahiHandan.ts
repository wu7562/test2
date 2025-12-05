// src/types/getNohinKahiHandan.ts
import { ResponseBase } from './http'

/**
 * 納品可否判断入力画面検索 API リクエスト
 * @property requestparameter リクエストパラメーター
 */
export type GetRequest = {
  requestparameter: string
}

/**
 * 納品可否判断入力画面検索 API レスポンス
 */
export type GetResponse = {
  /** 患者ID */
  i_knjjh_id: string
  /** 患者イニシャル */
  i_knjjh_initial: string
  /** 性別 */
  i_knjjh_gender: string
  /** 体重 */
  i_knjjh_weight: string
  /** 生年月日 */
  i_knjjh_birth_date: string
  /** 処方元医療機関名 */
  i_shoho_moto_shisetsu_name: string
  /** 処方元医療機関DCFコード */
  i_shoho_moto_dcf_cod: string
  /** 院内識別番号 */
  i_medical_no: string
  /** 診療科 */
  i_sinryoka_nm: string
  /** 医師名 */
  i_dr: string
  /** 医師DCFコード */
  i_dr_dcf_cod: string
  /** 薬剤名 */
  i_drug_nm: string
  /** 薬剤JANコード */
  i_yakuzai_jan_code: string
  /** 規格/容量 */
  i_kikaku_yoryo: string
  /** 注文数 */
  i_ord_su: string
  /** 受発注日 */
  i_ju_hacchu_ymd: string
  /** 希望処方予定日 */
  i_kibo_shoho_yotei_ymd: string
  /** 希望納品日 */
  i_kibo_nohin_ymd: string
  /** 納品予定日 */
  i_nohin_yotei_ymd: string
  /** 投与予定日 */
  i_toyo_yotei_ymd: string
  /** 投与日数 */
  i_toyo_nissu: string
  /** 注文Vial数 */
  i_toyo_vial_count: string
  /** 納品先得意先コード */
  i_nohin_tokui_cod: string
  /** 納品先施設名 */
  i_nohin_name: string
  /** スズケン支店名・担当者名 */
  i_suzuken_name: string
  /** FAX番号 */
  i_fax_no: string
  /** エンドユーザー施設名 */
  i_end_user_sst: string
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
