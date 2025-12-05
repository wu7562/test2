import { ResponseBase } from "./http"

/**
 * 得意先一覧取得 API リクエスト
 * @property tok_cod - 得意先コード
 */
export type GetRequest = {
    tok_cod: string
}

/**
 * 得意先一覧取得 API レスポンス
 * @property lst_tok_inf - 得意先情報リスト					
 */
export type GetResponse = {
    lst_tok_inf: Array<Lst_tok_inf>
} & ResponseBase

/**
 * 得意先一覧取得 API レスポンス
 * @property tok_cod - 得意先コード		
 * @property tok_nm - 得意先名					
 * @property prop_data_flg - 提案データフラグ									
 */
export type Lst_tok_inf = {
    tok_cod: string
    tok_nm: string
    prop_data_flg: string
}
