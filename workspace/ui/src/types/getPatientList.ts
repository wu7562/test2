import { ResponseBase } from './http'

/**
 * 患者ID一覧画面初期表示情報取得 API リクエスト
 * @property requestparameter  リクエストパラメーター
 */
export type GetRequest = {
  requestparameter: string
}

/**
 * 患者ID一覧画面初期表示情報取得 API レスポンス
 * @property lst_maker_inf メーカー情報
 * @property lst_medicine_inf 薬剤情報
 */
export type GetResponse = {
  lst_maker_inf: Array<MakerInfoWithInits>
  lst_medicine_inf: Array<MedicineInfoWithInits>
} & ResponseBase

/**
 * メーカー情報
 * @property mak_id メーカーID
 * @property mak_nm メーカー名
 */
export type MakerInfoWithInits = {
  mak_id: string
  mak_nm: string
}

/**
 * 薬剤情報
 * @property sho_cod 商品コード
 * @property med_nm 薬剤名
 */
export type MedicineInfoWithInits = {
  sho_cd: string
  med_nm: string
}
