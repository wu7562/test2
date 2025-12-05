import { ResponseBase } from './http'

/**
 * 納品可否依頼一覧 API リクエスト
 * @property limit ページ行数
 * @property offset オフセット
 * @property knjjh_id 患者ID
 * @property nohin_kahi_handan_kekka_irai 納品可否判断結果_依頼
 * @property nohin_kahi_handan_kekka_nouhinka 納品可否判断結果_納品可
 * @property nohin_kahi_handan_kekka_sashimodoshi 納品可否判断結果_差し戻し
 * @property nohin_kahi_handan_kekka_sakujo 納品可否判断結果_削除
 * @property kikaku_id 企画ID
 * @property irai_kaishi_ymd 依頼開始日
 * @property irai_shuryo_ymd 依頼終了日
 */
export type GetRequest = {
  /** ページ行数 */
  limit: number
  /** オフセット */
  offset: number
  /** 患者ID */
  knjjh_id: string
  /** 納品可否判断結果_依頼 */
  nohin_kahi_handan_kekka_irai: string
  /** 納品可否判断結果_納品可 */
  nohin_kahi_handan_kekka_nouhinka: string
  /** 納品可否判断結果_差し戻し */
  nohin_kahi_handan_kekka_sashimodoshi: string
  /** 納品可否判断結果_削除 */
  nohin_kahi_handan_kekka_sakujo: string
  /** 企画ID */
  kikaku_id: string
  /** 依頼開始日 */
  irai_kaishi_ymd: string
  /** 依頼終了日 */
  irai_shuryo_ymd: string
}

/**
 * 納品可否依頼一覧 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property nb_err_cod 内部エラーコード
 * @property err_msg エラーメッセージ
 * @property err_level エラーメッセージレベル
 * @property sp_nohin 納品可否依頼一覧リスト
 */
export type GetResponse = {
  /** 総件数 */
  all_su: number
  /** 開始行 */
  sta_row: number
  /** 終了行 */
  end_row: number
  /** 納品可否依頼一覧リスト */
  sp_nohin: Array<DeliveryRequestListInfo>
} & ResponseBase

/**
 * 納品可否依頼一覧
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 * @property knjjh_id 患者ID
 * @property kikaku_mei 企画名
 * @property nouhin_kahi_cd 納品可否判断結果コード
 * @property nouhin_kahi 納品可否判断結果
 * @property trk_ymd 登録日時
 * @property shoho_moto_iryokikan_mei 処方元医療機関名
 * @property shinryoka_mei 診療科名
 * @property ishi_mei 医師名
 * @property seihin_mei 製品名
 * @property kikaku_yoryo 規格/容量
 * @property toyo_vial_count 注文数
 * @property kibo_shoho_yotei_ymd 納品予定日(希望納期)
 * @property tok_ryk_mei_kj 納品先施設名
 * @property shiten_tanto_mei スズケン支店名・担当者名
 * @property tok_tel_no 電話番号
 * @property tok_fax_no FAX番号
 */
export type DeliveryRequestListInfo = {
  /** 納品可否判断情報内部ID */
  nohinkahi_joho_id: string
  /** 患者ID */
  knjjh_id: string
  /** 企画名 */
  kikaku_mei: string
  /** 納品可否判断結果コード */
  nohin_kahi_cd: number
  /** 納品可否判断結果 */
  nohin_kahi: string
  /** 登録日時 */
  trk_ymd: string
  /** 処方元医療機関名 */
  shoho_moto_iryokikan_mei: string
  /** 診療科名 */
  shinryoka_mei: string
  /** 医師名 */
  ishi_mei: string
  /** 製品名 */
  seihin_mei: string
  /** 規格/容量 */
  kikaku_yoryo: string
  /** 注文数 */
  toyo_vial_count: number
  /** 納品予定日(希望納期) */
  kibo_shoho_yotei_ymd: string
  /** 納品先施設名 */
  tok_ryk_mei_kj: string
  /** スズケン支店名・担当者名 */
  shiten_tanto_mei: string
  /** 電話番号 */
  tok_tel_no: string
  /** FAX番号 */
  tok_fax_no: string
}
