import { ResponseBase } from './http'

/**
 * 状態一覧画面検索 API リクエスト
 * @property limit ページ行数
 * @property offset オフセット
 * @property com_cd 会社コード
 * @property eigyobu_cd 営業部コード
 * @property siten_cd　支店コード
 * @property ka_cd  課コード
 * @property stat_kanj_id 状態(患者ID)
 * @property stat_shourei 状態(症例)
 * @property kikaku_id 企画ID
 * @property kanj_id 患者ID
 * @property uriage_date_st 売上開始日
 * @property uriage_date_ed 売上終了日
 */
export type GetRequest = {
  /** ページ行数 */
  limit: number
  /** オフセット */
  offset: number
  /** 会社コード */
  ksh_cod: string
  /** 営業部コード */
  egb_cod: string
  /**支店コード */
  stn_cod: string
  /**課コード */
  ka_cod:string
  /** 状態(患者ID) */
  sts_knjjh_id: string
  /** 状態(症例) */
  sts_shore_nyuryoku: string
  /** 企画ID */
  kkk_id: string
  /** 患者ID */
  knjjh_id: string
  /** 売上開始日 */
  urg_ymd_stt: string
  /** 売上終了日 */
  urg_ymd_end: string
}

/**
 * 状態一覧画面検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property spa_inf SP販売実績情報リスト
 */
export type GetResponse = {
  /** 総件数 */
  all_su: number
  /** 開始行 */
  sta_row: number
  /** 終了行 */
  end_row: number
  /** SP販売実績情報リスト */
  status_list: Array<StatusListInfo>
} & ResponseBase

/**
 * 状況一覧情報
 * @property torikeshi_sakujo_kahi 受注取消/削除リンク可否
 * @property knjjh_id 患者ID
 * @property knjjh_initial 患者イニシャル
 * @property knjjh_sex 性別
 * @property knjjh_weight 体重
 * @property knjjh_birthday 生年月日
 * @property knjjh_iryokikan_mei 医療機関名
 * @property knjjh_iryokikan_dcf 医療機関DCFコード
 * @property pt_id_for_hco 院内識別番号
 * @property kensa_1_mei 検査名①
 * @property kensa_1_umu 検査名①有無
 * @property kensa_2_mei 検査名①
 * @property kensa_2_umu 検査名①有無
 * @property sesshuzumi_wakuchin_mei 接種済みワクチン
 * @property sesshuzumi_wakuchin_umu 接種済みワクチン有無
 * @property chiryoreki_mei 治療歴
 * @property chiryoreki_umu 治療歴有無
 * @property toyo_shoho_start_ymd 投与(処方)開始予定日
 * @property toyo_shoho_su 投与(処方)数
 * @property toyo_shoho_ryo 投与(処方)量
 * @property biko_1_knjjh 備考1
 * @property biko_2_knjjh 備考2
 * @property biko_3_knjjh 備考3
 * @property biko_4_knjjh 備考4
 * @property biko_5_knjjh 備考5
 * @property tok_cod 得意先CD
 * @property tok_ryk_mei_kj 得意先名
 * @property tok_mei_kahi 得意先施設名リンク可否
 * @property jan_cod JANコード
 * @property seihin_mei 製品名
 * @property kikaku_yoryo 規格/容量
 * @property toyo_vial_count 数量
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property uriage_ymd 売上計上年月日
 * @property uriage_num 売上数量
 * @property knjjh_id_nyuryoku_status 患者ID入力ステータス
 * @property spnohin_his_status 症例入力ステータス
 * @property nohin_kahi_nyuryoku_status 納品可否入力ステータス
 * @property kibo_nohin_ymd 納品予定日(希望納期)
 * @property toyo_yotei_ymd 投与(処方)予定日
 * @property shoho_moto_dcf_cod 処方元医療機関DCFコード
 * @property shoho_moto_iryokikan_mei 処方元医療機関
 * @property shinryoka_mei 診療科名
 * @property ishi_mei 医師名
 * @property endoyuza_shisetsu_mei エンドユーザー施設名
 * @property kahi_handan_kekka_hosoku 可否判断における補足
 * @property shoho_cnt 処方回数
 * @property shoho_ymd 処方日
 * @property shoho_ymd_fumei 処方日不明
 * @property shoho_days 処方日数
 * @property toyo_ymd 投与日
 * @property toyo_ymd_fumei 投与日不明
 * @property toyo_amt 投与(処方)量
 * @property next_toyo_ymd 次回処方予定日
 * @property next_toyo_ymd_fumei 次回処方予定日不明
 * @property mr_rnrk_zku MRへの連絡
 * @property his_nyuryoku_sya 症例入力者
 * @property knjjh_dlt_ymd 患者ID削除日
 * @property nohinkahi_joho_dlt_ymd 納品可否依頼削除日
 * @property biko_1_nohin 備考1
 * @property biko_2_nohin 備考2
 * @property biko_3_nohin 備考3
 * @property biko_4_nohin 備考4
 * @property biko_5_nohin 備考5
 * @property biko_1_his 備考1
 * @property biko_2_his 備考2
 * @property biko_3_his 備考3
 * @property biko_4_his 備考4
 * @property biko_5_his 備考5
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 * @property ret_del_link 受注取消/削除リンク
 */
export type StatusListInfo = {
  /**受注取消/削除リンク可否 */
  torikeshi_sakujo_kahi: string
  /**患者ID*/
  knjjh_id: string
  /**患者イニシャル */
  knjjh_initial: string
  /** 性別 */
  knjjh_sex: string
  /** 体重*/
  knjjh_weight: string
  /** 生年月日*/
  knjjh_birthday: string
  /**医療機関名 */
  knjjh_iryokikan_mei: string
  /**医療機関DCFコード */
  knjjh_iryokikan_dcf: string
  /**院内識別番号 */
  pt_id_for_hco: string
  /** 検査名①*/
  kensa_1_mei: string
  /** 検査名①有無*/
  kensa_1_umu: string
  /** 検査名②*/
  kensa_2_mei: string
  /** 検査名②有無*/
  kensa_2_umu: string
  /**接種済ワクチン */
  sesshuzumi_wakuchin_mei: string
  /**接種済ワクチン有無 */
  sesshuzumi_wakuchin_umu: string
  /**治療歴 */
  chiryoreki_mei: string
  /**治療歴有無 */
  chiryoreki_umu: string
  /**投与(処方)開始予定日 */
  toyo_shoho_start_ymd: string
  /**投与(処方)数 */
  toyo_shoho_su: string
  /**投与(処方)量 */
  toyo_shoho_ryo: string
  /**備考1 */
  biko_1_knjjh: string
  /**備考2 */
  biko_2_knjjh: string
  /**備考3 */
  biko_3_knjjh: string
  /**備考4 */
  biko_4_knjjh: string
  /**備考5 */
  biko_5_knjjh: string
  /**得意先CD */
  tok_cod: string
  /**得意先名 */
  tok_ryk_mei_kj: string
  /**得意先施設名リンク可否 */
  tok_mei_kahi: string
  /**JANコード*/
  jan_cod: string
  /**製品名 */
  seihin_mei: string
  /**規格/容量 */
  kikaku_yoryo: string
  /**数量 */
  toyo_vial_count: string
  /**伝票部No. */
  dpy_bno: string
  /**伝票課No.(外部) */
  dpy_kno_gb: string
  /**伝票No. */
  dpy_no: string
  /**伝票行No. */
  dpy_lno: string
  /**伝票年月日 */
  dpy_ymd: string
  /**売上計上年月日 */
  uriage_ymd: string
  /**売上数量 */
  uriage_num: string
  /**患者ID入力ステータス */
  knjjh_id_nyuryoku_status: string
  /**症例入力ステータス */
  spnohin_his_status: string
  /**納品可否入力ステータス */
  nohin_kahi_nyuryoku_status: string
  /**納品予定日(希望納期) */
  kibo_nohin_ymd: string
  /**投与(処方)予定日 */
  toyo_yotei_ymd: string
  /**処方元医療機関DCFコード */
  shoho_moto_dcf_cod: string
  /**処方元医療機関名 */
  shoho_moto_iryokikan_mei: string
  /**診療科名 */
  shinryoka_mei: string
  /**医師名 */
  ishi_mei: string
  /**エンドユーザー施設名 */
  endoyuza_shisetsu_mei: string
  /**可否判断における補足 */
  kahi_handan_kekka_hosoku: string
  /**処方回数 */
  shoho_cnt: string
  /**処方日 */
  shoho_ymd: string
  /**処方日不明 */
  shoho_ymd_fumei: string
  /**処方日数 */
  shoho_days: string
  /**投与日 */
  toyo_ymd: string
  /**投与日不明 */
  toyo_ymd_fumei: string
  /**投与(処方)量 */
  toyo_amt: string
  /**次回処方予定日 */
  next_toyo_ymd: string
  /**次回処方予定日不明 */
  next_toyo_ymd_fumei: string
  /**MRへの連絡 */
  mr_rnrk_zku: string
  /** 症例入力者*/
  his_nyuryoku_sya: string
  /**患者ID削除日 */
  knjjh_dlt_ymd: string
  /**納品可否依頼削除日 */
  nohinkahi_joho_dlt_ymd: string
  /**備考1 */
  biko_1_nohin: string
  /**備考2 */
  biko_2_nohin: string
  /**備考3 */
  biko_3_nohin: string
  /**備考4 */
  biko_4_nohin: string
  /**備考5 */
  biko_5_nohin: string
  /**備考1 */
  biko_1_his: string
  /**備考2 */
  biko_2_his: string
  /**備考3 */
  biko_3_his: string
  /**備考4 */
  biko_4_his: string
  /**備考5 */
  biko_5_his: string
  /**納品可否判断情報内部ID */
  nohinkahi_joho_id: string
  /**受注取消/削除リンク */
  ret_del_link?: string
  /**得意先施設名リンク */
  tok_name_link?: string
  /**伝票No結合 */
  dpy_no_full?: string
}
