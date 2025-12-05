import { ResponseBase } from './http'

/**
 * 状況一覧画面初期表示情報取得 API リクエスト
 * 
 */
export type GetRequest = {
  
}

/**
 * 状況一覧画面初期表示情報取得 API レスポンス
 * @property lst_ksh_inf 会社情報
 * @property lst_bu_inf 営業部情報
 * @property lst_stn_inf 支店情報
 * @property lst_ka_inf 課情報
 *
 */
export type GetResponse = {
  lst_ksh_inf: KaishaInfoWithInits
  lst_bu_inf: EigyobuInfoWithInits
  lst_stn_inf: ShitenInfoWithInits
  lst_ka_inf: KaInfoWithInits
  // lst_tts_inf: Array<TantousyaInfoWithInits>
} & ResponseBase

/**
 * 会社情報
 * @property ksh_cod 会社No.
 * @property ksh_nm 会社名
 * @property hnk_flg 変更可否
 * @property def_flg デフォルト表示有無
 */
export type KaishaInfoWithInits = {
  ksh_cod: string | null
  ksh_nm: string | null
  hnk_flg: string
  def_flg:string
}

/**
 * 営業部情報
 * @property bu_cod 部No.
 * @property bu_nm 部名
 * @property hnk_flg 変更可否
 * @property def_flg デフォルト表示有無
 */
export type EigyobuInfoWithInits = {
  bu_cod: string | null
  bu_nm: string | null
  hnk_flg: string
  def_flg: string
}

/**
 * 支店情報
 * @property stn_cod 支店No.
 * @property stn_nm 支店名
 * @property hnk_flg 変更可否
 * @property def_flg デフォルト表示有無
 */
export type ShitenInfoWithInits = {
  stn_cod: string | null
  stn_nm: string | null
  hnk_flg: string
  def_flg: string
}

/**
 * 課情報
 * @property ka_cod 課No.
 * @property ka_nm 課名
 * @property hnk_flg 変更可否
 * @property def_flg デフォルト表示有無
 */
export type KaInfoWithInits = {
  ka_cod: string | null
  ka_nm: string | null
  hnk_flg: string
  def_flg: string
}