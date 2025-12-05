import { ResponseBase } from './http'

/**
 * 患者情報更新 API リクエスト
 * @property requestparameter  リクエストパラメーター
 * @property i_knjjh_id  患者ID
 * @property i_kikaku_id  企画ID
 * @property i_knjjh_iryokikan_dcf  医療機関DCF
 * @property i_knjjh_innaishikibetsu_number  院内識別番号
 * @property i_knjjh_initial  患者イニシャル
 * @property i_knjjh_shuji  主治医
 * @property i_knjjh_sex  患者性別
 * @property i_knjjh_weight  患者体重
 * @property i_knjjh_birthday  患者生年月日
 * @property i_knjjh_sinryoka_nm  診療科名
 * @property i_knjjh_toyo_st_ymd  投与（処方）開始予定日
 * @property i_knjjh_toyo_honsu  投与（処方）本数
 * @property i_knjjh_toyo_ryo_kai_days  投与（処方）量/回or日
 * @property i_sesshuzumi_wakuchin_mei  接種済みワクチン
 * @property i_sesshuzumi_wakuchin_umu  接種済みワクチン有無
 * @property i_chiryoreki_mei  治療歴
 * @property i_chiryoreki_umu  治療歴有無
 * @property i_kensa_1_mei  検査名①
 * @property i_kensa_1_umu  検査名①有無
 * @property i_kensa_2_mei  検査名②
 * @property i_kensa_2_umu  検査名②有無
 */
export type PostRequest = {
  requestparameter: string
   /** 患者ID */
  i_knjjh_id: string
  /** 企画ID */
  i_kikaku_id: string
  /** 医療機関DCF */
  i_knjjh_iryokikan_dcf: string
  /** 医療機関名 */
  i_knjjh_iryokikan_nm: string
  /** 院内識別番号 */
  i_knjjh_innaishikibetsu_number: string
  /** 患者イニシャル */
  i_knjjh_initial: string
  /** 主治医 */
  i_knjjh_shuji: string
  /** 患者性別 */
  i_knjjh_sex: string
  /** 患者体重 */
  i_knjjh_weight: string
  /** 患者生年月日 */
  i_knjjh_birthday: string
  /** 診療科名 */
  i_knjjh_sinryoka_nm: string
  /** 投与（処方）開始予定日 */
  i_knjjh_toyo_st_ymd: string
  /** 投与（処方）本数 */
  i_knjjh_toyo_honsu: string
  /** 投与（処方）量/回or日 */
  i_knjjh_toyo_ryo_kai_days: string
  /** 接種済みワクチン */
  i_sesshuzumi_wakuchin_mei: string
  /** 接種済みワクチン有無 */
  i_sesshuzumi_wakuchin_umu: string
  /** 治療歴 */
  i_chiryoreki_mei: string
  /** 治療歴有無 */
  i_chiryoreki_umu: string
  /** 検査名① */
  i_kensa_1_mei: string
  /** 検査名①有無 */
  i_kensa_1_umu: string
  /** 検査名② */
  i_kensa_2_mei: string
  /** 検査名②有無 */
  i_kensa_2_umu: string
}

/**
 * 施設情報更新 API レスポンス
 */
export type PostResponse = ResponseBase
