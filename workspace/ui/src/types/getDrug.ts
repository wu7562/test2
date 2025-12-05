import { ResponseBase } from './http'

/**
 * 薬剤名・規格/容量取得 API リクエスト
 * @property pre_kikaku_id 商品コード
 */
export type GetRequest = { 
  /** 企画ID */
  pre_kikaku_id: string
}

/**
 * 薬剤名・規格/容量取得 API レスポンス
 * @property　lst_yaku_inf　薬剤情報
 */
export type GetResponse = {
  /** 薬剤情報 */
  lst_yaku_inf: Array<DrugInfo>
} & ResponseBase

/**
 * 薬剤名・規格/容量取得 API 明細レスポンス
 * @property　syh_nm　商品名
 * @property　syh_cap　商品規格容量名
 * @property　naibu_syh_cod　内部商品コード
 * @property　jan_cod　JANコード
 */
export type DrugInfo = {
  /** 商品名 */
  syh_nm: string
  /** 商品規格容量名 */
  syh_cap: string
  /** 内部商品コード */
  naibu_syh_cod: string
  /** JANコード */
  jan_cod: string
}
