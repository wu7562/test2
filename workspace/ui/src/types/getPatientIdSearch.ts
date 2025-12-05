import { ResponseBase } from './http'

/**
 * 納品可否明細(納品可否依頼入力)検索 API リクエスト
 * @property kanja_id 患者ID
 * @property kikaku_id 企画ID
 */
export type GetRequest = {
  /** 患者ID */
  kanja_id: string
  /** 企画ID */
  kikaku_id: string
}

/**
 * 納品可否明細(納品可否依頼入力)検索 API レスポンス
 * @property nohin_inf 納品情報リスト
 */
export type GetResponse = {
  /** 納品情報リスト */
  nohin_inf: Array<NohinInfo>
} & ResponseBase

/**
 * 納品情報
 * @property nohin_iryo_nm 処方元医療機関名
 * @property nohin_iryo_cod 処方元医療機関DCFコード
 * @property nohin_shinryo_nm 診療科名
 * @property nohin_ishi_nm 医師名
 * @property nohin_yaku_nm 製品名
 * @property nohin_kkk_ryo 規格/容量
 * @property nohin_tokui_cod 納品先得意先コード
 * @property nohin_shiten_tanto スズケン支店名・担当者名
 * @property nohin_tokui_tel 電話番号
 * @property nohin_tokui_fax FAX番号
 * @property nohin_end_nm エンドユーザー施設名
 * @property nohin_biko1 備考1
 * @property nohin_biko2 備考2
 * @property nohin_biko3 備考3
 * @property nohin_biko4 備考4
 * @property nohin_biko5 備考5
 * @property nohin_zen_kahi 前回可否判断
 */
export type NohinInfo = {
  /** 処方元医療機関名 */
  nohin_iryo_nm: string
  /** 処方元医療機関DCFコード */
  nohin_iryo_cod: string
  /** 診療科名 */
  nohin_shinryo_nm: string
  /** 医師名 */
  nohin_ishi_nm: string
  /** 内部商品コード */
  nb_sycd_new: string
  /** JANコード */
  jan_cod: string
  /** 製品名 */
  nohin_yaku_nm: string
  /** 規格/容量 */
  nohin_kkk_ryo: string
  /** 納品先得意先コード */
  nohin_tokui_cod: string
  /** スズケン支店名・担当者名 */
  nohin_shiten_tanto: string
  /** 電話番号 */
  nohin_tokui_tel: string
  /** FAX番号 */
  nohin_tokui_fax: string
  /** エンドユーザー施設名 */
  nohin_end_nm: string
  /** 備考1 */
  nohin_biko1: string
  /** 備考2 */
  nohin_biko2: string
  /** 備考3 */
  nohin_biko3: string
  /** 備考4 */
  nohin_biko4: string
  /** 備考5 */
  nohin_biko5: string
  /** 前回可否判断 */
  nohin_zen_kahi: string
}
