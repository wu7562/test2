import { ResponseBase } from './http'
import { Headers, ItemsBase } from './table'

/**
 * 得意先検索 API リクエスト
 * @property limit  ページ行数
 * @property offset  オフセット
 * @property ksh_cod　会社No
 * @property egb_cod　部No
 * @property stn_cod　支店No（内部）
 * @property tok_cod　得意先コード
 * @property tok_nm　得意先名
 * @property tok_telno　電話番号
 */
export type GetRequest = {
  limit: number
  offset: number
  ksh_cod: string
  egb_cod: string
  stn_cod: string
  tok_cod: string
  tok_nm: string
  tok_telno: string
}

/**
 * 得意先検索 API レスポンス
 * @property all_su　総件数
 * @property sta_row　開始行
 * @property end_row　終了行
 * @property lst_tok_sst_inf 得意先情報
 */
export type GetResponse = {
  all_su: number
  sta_row: number
  end_row: number
  lst_tok_sst_inf: Array<Lst_tok_sst_inf>
} & ResponseBase

/**
 * 得意先検索 API リスト部レスポンス
 * @property tok_sst_cod 得意先コード
 * @property tok_sst_nm　得意先名
 * @property tok_sst_adr　住所
 * @property tok_tel_no　ＴＥＬ
 * @property usr_ksh_nm　会社
 * @property usr_egb_nm　営業部
 * @property usr_bch_nm　支店
 */
export type Lst_tok_sst_inf = {
  tok_sst_cod: string
  tok_sst_nm: string
  tok_sst_adr: string
  tok_tel_no: string
  usr_ksh_nm: string
  usr_egb_nm: string
  usr_bch_nm: string
}

/**
 * 得意先検索 ヘッダー 定義
 * @property class クラス
 * @property width 横幅
 */
export type SearchCustomerHeaders = {
  class: string
  width: string
} & Headers

/**
 * 得意先検索 検索結果 型定義
 * @property tok_sst_cod 得意先コード
 * @property tok_sst_nm 得意先名
 * @property tok_sst_adr 住所
 * @property tok_tel_no TEL
 * @property usr_ksh_nm 会社
 * @property usr_bch_nm 営業部
 * @property usr_egb_nm 支店
 */
export type SearchCustomerItems = {
  tok_sst_cod: string
  tok_sst_nm: string
  tok_sst_adr: string
  tok_tel_no: string
  usr_ksh_nm: string
  usr_bch_nm: string
  usr_egb_nm: string
} & ItemsBase
