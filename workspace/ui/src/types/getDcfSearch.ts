import { ResponseBase } from './http'

/**
 * 処方元検索 API リクエスト
 * @property limit ページ行数
 * @property offset オフセット
 * @property pre_nm 処方元名（正式）
 * @property pre_prf_cod 都道府県コード
 * @property pre_adr 住所
 * @property pre_tel_no 電話番号
 */
export type GetRequest = {
    /** ページ行数 */
    limit: number
    /** オフセット */
    offset: number
    /** 処方元名（正式） */
    pre_nm: string
    /** 都道府県コード */
    pre_prf_cod: string
    /** 住所 */
    pre_adr?: string
    /** 電話番号 */
    pre_tel_no?: string
}

/**
 * 処方元検索 API レスポンス
 * @property all_su 総件数
 * @property sta_row 開始行
 * @property end_row 終了行
 * @property lst_pre_inf 処方元情報リスト
 */
export type GetResponse = {
    /** 総件数 */
    all_su: number
    /** 開始行 */
    sta_row: number
    /** 終了行 */
    end_row: number
    /** 処方元リスト */
    lst_pre_inf: Array<PrescriptionInfo>
} & ResponseBase

/** 処方元医療機関
 * @property pre_nm 処方元医療機関名（正式）
 * @property pre_adr 住所
 * @property pre_tel_no 電話番号
 * @property pre_dcf_cod DCFコード
 * @property pre_ryk_nm 正式施設名（略式）
 */
export type PrescriptionInfo = {
    /** 処方元医療機関名（正式） */
    pre_nm: string
    /** 住所 */
    pre_adr: string
    /** 電話番号 */
    pre_tel_no: string
    /** DCFコード */
    pre_dcf_cod: string
    /** 正式施設名（略式） */
    pre_ryk_nm: string
}
