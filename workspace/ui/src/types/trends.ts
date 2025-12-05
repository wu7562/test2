import { ResponseBase } from './http'
import { Headers, ItemsBase } from './table'

/**
 * 適応症取得 適応症情報
 * @property syhcd　商品内部コード
 * @property mkr_nm　メーカー
 * @property syh_nm　品名
 * @property kkk_yry　規格容量
 * @property ssyu_nou_ymd　最終納品日
 * @property hch_jsk　発注実績
 * @property hen_jsk　返品実績
 */

export type Contents = {
  syhcd: number
  mkr_nm: string
  syh_nm: string
  kkk_yry: string
  ssyu_nou_ymd: string
  hch_jsk: [
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string
  ]
  hen_jsk: [
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string,
    string
  ]
}

/**
 * 適応症一覧 ヘッダー 型定義
 * @property class　クラス
 * @property width　横幅
 */
export type AchieveHeaders = Headers & {
  class: string
  width: string
}

// export type AchieveItems = ItemsBase & {
//   term:string
//   last_week:string
//   two_w:string
//   three_w:string
//   four_w:string
//   five_w:string
//   six_w:string
//   seven_w:string
//   eight_w:string
//   nine_w:string
//   ten_w:string
//   elev_w:string
//   twel_w:string
// };
