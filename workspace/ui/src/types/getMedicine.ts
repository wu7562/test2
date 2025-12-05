import { ResponseBase } from './http'

/**
 * 薬剤名一覧取得 API リクエスト
 * @property sho_cd 商品コード
 */
export type GetRequest = { [key: string]: never }

/**
 * 薬剤名一覧取得 API レスポンス
 * @property　MedicineInfo　薬剤情報
 */
export type GetResponse = {
  lst_medicine_inf: Array<MedicineInfo>
} & ResponseBase

/**
 * 薬剤名一覧取得 API 明細レスポンス
 * @property　sho_cd　商品コード
 * @property　mad_nm　薬剤名
 */
export type MedicineInfo = {
  sho_cd: string
  med_nm: string
}
