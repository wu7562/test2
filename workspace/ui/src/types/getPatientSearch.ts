import { ResponseBase } from './http'

/**
 * 患者情報取得 API リクエスト
 * @property requestparameter  リクエストパラメーター
 */
export type GetRequest = {
  requestparameter: string
}

/**
 * 患者情報取得 API レスポンス
 * @property i_knjjh_id 患者ID
 * @property i_kikaku_id 企画ID
 * @property i_knjjh_iryokikan_dcf 医療機関DCF
 * @property i_knjjh_toyoseihin_jan_cod 投与製品JANコード
 * @property i_knjjh_innaishikibetsu_number 院内識別番号
 * @property i_knjjh_initial 患者イニシャル
 * @property i_knjjh_ishi_dcf 医師DCF
 * @property i_knjjh_shuji 主治医
 * @property i_pt_id_for_hco 患者識別番号
 * @property i_knjjh_sex 患者性別
 * @property i_knjjh_weight 患者体重
 * @property i_knjjh_birthday 患者生年月日
 * @property i_knjjh_dlt_fg 削除済みフラグ
 * @property i_knjjh_trk_ymd 患者情報登録年月日
 * @property i_knjjh_hnk_ymd 患者情報変更年月日
 * @property i_knjjh_hnk_ymd 患者情報削除年月日
 * @property i_sesshuzumi_wakuchin_mei 接種済みワクチン
 * @property i_sesshuzumi_wakuchin_umu 接種済みワクチン有無
 * @property i_chiryoreki_mei 治療歴
 * @property i_chiryoreki_umu 治療歴有無
 * @property i_kensa_1_mei 検査名①
 * @property i_kensa_1_umu 検査名①有無
 * @property i_kensa_2_mei 検査名②
 * @property i_kensa_2_umu 検査名②有無
 * @property i_trk_ymd 登録日
 */
export type GetResponse = {
  /** 患者ID */
  i_knjjh_id: string
  /** 企画ID */
  i_kikaku_id: string
  /** 医療機関DCF */
  i_knjjh_iryokikan_dcf: string
  /** 医療機関名 */
  i_knjjh_iryokikan_nm: string
  /** 投与製品JANコード */
  i_knjjh_toyoseihin_jan_cod: string
  /** 薬剤名 */
  i_knjjh_yakuzai_nm: string
  /** 院内識別番号 */
  i_knjjh_innaishikibetsu_number: string
  /** 患者イニシャル */
  i_knjjh_initial: string
  /** 医師DCF */
  i_knjjh_ishi_dcf: string
  /** 主治医 */
  i_knjjh_shuji: string
  /** 患者識別番号 */
  i_pt_id_for_hco: string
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
  /** 備考1 */
  i_knjjh_biko_1: string
  /** 備考2 */
  i_knjjh_biko_2: string
  /** 備考3 */
  i_knjjh_biko_3: string
  /** 備考4 */
  i_knjjh_biko_4: string
  /** 備考5 */
  i_knjjh_biko_5: string
  /** メール送信ステータス */
  i_email_send_status: string
  /** 削除済みフラグ */
  i_knjjh_dlt_fg: string
  /** 患者情報登録年月日 */
  i_knjjh_trk_ymd: string
  /** 患者情報変更年月日 */
  i_knjjh_hnk_ymd: string
  /** 患者情報削除年月日 */
  i_knjjh_hsh_ymd: string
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
  /** 登録日 */
  i_trk_ymd: string

} & ResponseBase
