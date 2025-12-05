import { ResponseBase } from './http'

/**
 * SP症例明細画面初期表示 API リクエスト
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 */
export type GetRequest = {
  nohinkahi_joho_id: string
}

/**
 * SP症例明細画面初期表示 API レスポンス
 * @property kikaku_mei 企画名
 * @property knjjh_id  患者ID
 * @property shoho_moto_iryokikan_code  処方元医療機関コード
 * @property shoho_moto_iryokikan_name  処方元医療機関名
 * @property shinryoka_mei 診療科名
 * @property ishi_mei  医師名
 * @property seihin_mei  製品名
 * @property toyo_vial_count  注文数
 * @property nohin_ymd  納品日
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 * @property toyo_ymd 投与日
 * @property toyo_ymd_flg 投与日不明フラグ
 * @property shoho_ymd  処方日
 * @property shoho_ymd_flg  処方日不明フラグ
 * @property toyo_cnt  投与(処方)回数
 * @property toyo_cnt_flg  投与(処方)回数不明フラグ
 * @property toyo_amt 投与(処方)量
 * @property shoho_days 処方日数
 * @property next_toyo_ymd  次回投与(処方)予定日
 * @property next_toyo_ymd_flg  次回投与(処方)予定日不明フラグ
 * @property tok_ryk_mei_kj_code 納品先施設名コード
 * @property tok_ryk_mei_kj  納品先施設名
 * @property mr_rnrk_zku  MRへの連絡
 * @property biko_1  備考1
 * @property biko_2  備考2
 * @property biko_3  備考3
 * @property biko_4  備考4
 * @property biko_5  備考5
 */
export type GetResponse = {
  /**企画ID */
  kikaku_id:string
  /**企画名 */
  kikaku_mei:string
  /** 患者ID */
  knjjh_id: string
  /**処方元医療機関コード */
  shoho_moto_iryokikan_code:string
  /** 処方元医療機関名 */
  shoho_moto_iryokikan_name: string
  /**診療科名 */
  shinryoka_mei:string
  /** 医師名 */
  ishi_mei: string
  /** 製品名 */
  seihin_mei: string
  /**注文数  */
  toyo_vial_count: string
  /** 納品日 */
  nohin_ymd: string
  /**  納品可否判断情報内部ID */
  nohinkahi_joho_id: string
  /**投与日 */
  toyo_ymd:string
  /**投与日不明 */
  toyo_ymd_flg:string
  /** 処方日 */
  shoho_ymd: string
  /** 処方日不明 */
  shoho_ymd_flg: string
  /** 投与(処方)回数 */
  toyo_cnt: string
  /** 投与(処方)回数不明 */
  toyo_cnt_flg: string
  /**投与(処方)量 */
  toyo_amt:string
  /**処方日数 */
  shoho_days:string
  /** 次回投与(処方)予定日 */
  next_toyo_ymd: string
  /** 次回投与(処方)予定日不明 */
  next_toyo_ymd_flg: string
  /**納品先施設名コード */
  tok_ryk_mei_kj_code:string
  /** 納品先施設名 */
  tok_ryk_mei_kj: string
  /** MRへの連絡 */
  mr_rnrk_zku: string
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
} & ResponseBase
