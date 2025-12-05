import { ResponseBase } from "./http"

/**
 * 支店一覧取得 API リクエスト
 * @property ksh_no 会社No
 * @property bu_no  部No
 */
export type GetRequest = {
    ksh_no: string,
    bu_no: string,
}

/**
 * 支店一覧取得 API レスポンス
 * @property lst_stn_inf  支店情報
 */
export type GetResponse = {
    lst_stn_inf: Array<Lst_stn_inf>
} & ResponseBase

/**
 * 支店一覧取得 API 明細レスポンス
 *  @property stn_no  支店No
 *  @property stn_nm  支店名
 */
export type Lst_stn_inf = {
    stn_no: string, 
    stn_nm: string, 
}
