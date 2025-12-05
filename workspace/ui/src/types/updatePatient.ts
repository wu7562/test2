import { ResponseBase } from './http'

/**
 * 患者情報更新 API リクエスト
 * @property requestparameter  リクエストパラメーター
 * @property knjjh_id  患者ID
 * @property knjjh_iryokikan_dcf  医療機関DCF
 * @property knjjh_innaishikibetsu_number  院内識別番号
 * @property knjjh_initial  患者イニシャル
 * @property knjjh_shuji  主治医
 * @property knjjh_sex  患者性別
 * @property knjjh_weight  患者体重
 * @property knjjh_birthday  患者生年月日
 * @property knjjh_sinryoka_nm  診療科名
 * @property knjjh_toyo_st_ymd  投与（処方）開始予定日
 * @property knjjh_toyo_honsu  投与（処方）本数
 * @property knjjh_toyo_ryo_kai_days  投与（処方）量/回or日
 * @property sesshuzumi_wakuchin_mei  接種済みワクチン
 * @property sesshuzumi_wakuchin_umu  接種済みワクチン有無
 * @property chiryoreki_mei  治療歴
 * @property chiryoreki_umu  治療歴有無
 * @property kensa_1_mei  検査名①
 * @property kensa_1_umu  検査名①有無
 * @property kensa_2_mei  検査名②
 * @property kensa_2_umu  検査名②有無
 */
export type PostRequest = {
  /** 患者ID */
  knjjh_id: string
  /** 医療機関名 */
  knjjh_iryokikan_mei: string
  /** 医療機関DCFコード */
  knjjh_iryokikan_dcf: string
  /** 診療科名 */
  shinryoka_mei: string
  /** 医師名 */
  ishi_mei: string
  /** 院内識別番号 */
  pt_id_for_hco: string
  /** 患者イニシャル */
  knjjh_initial: string
  /** 性別 */
  knjjh_sex: string
  /** 生年月日 */
  knjjh_birthday: string
  /** 体重 */
  knjjh_weight: string

  /** 検査名① */
  kensa_1_mei: string
  /** 検査名①有無 */
  kensa_1_umu: string
  /** 検査名② */
  kensa_2_mei: string
  /** 検査名②有無 */
  kensa_2_umu: string

  /** 接種済みワクチン */
  sesshuzumi_wakuchin_mei: string
  /** 接種済みワクチン有無 */
  sesshuzumi_wakuchin_umu: string

  /** 治療歴 */
  chiryoreki_mei: string
  /** 治療歴有無 */
  chiryoreki_umu: string

  /** 投与（処方）開始予定日 */
  toyo_shoho_start_ymd: string
  /** 投与（処方）本数 */
  toyo_shoho_su: string
  /** 投与（処方）量 */
  toyo_shoho_ryo: string

  /** 備考1 */
  biko_1: string
  /** 備考2 */
  biko_2: string
  /** 備考3 */
  biko_3: string
  /** 備考4 */
  biko_4: string
  /** 備考5 */
  biko_5: string
}

/**
 * 施設情報更新 API レスポンス
 */
export type PostResponse = ResponseBase
