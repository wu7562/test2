import { ResponseBase } from './http'

/**
 * 状態一覧CSV出力 API リクエスト
 * @property ksh_cod 会社No.
 * @property egb_cod 営業部No.
 * @property stn_cod 支店No.
 * @property ka_cod 課No.
 * @property sts_knjjh_id 状態(患者ID)
 * @property sts_shore_nyuryoku 状態(症例入力)
 * @property kkk_id 企画ID
 * @property knjjh_id 患者ID
 * @property urg_ymd_stt 売上開始日
 * @property urg_ymd_end 売上終了日
 */
export type GetRequest = {
  ksh_cod: string
  egb_cod: string
  stn_cod: string
  ka_cod: string
  sts_knjjh_id: string
  sts_shore_nyuryoku: string
  kkk_id:string
  knjjh_id:string
  urg_ymd_stt:string
  urg_ymd_end: string
}

/**
 * 状態一覧CSV出力 API レスポンス
 */
export type GetResponse = {
} & ResponseBase
