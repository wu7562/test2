import { ResponseBase } from './http'

/**
 * 販売実績情報検索 API リクエスト
 * @property requestparameter  リクエストパラメーター
 */
export type GetRequest = {
  dpy_bno:string,
  dpy_kno_gb:string,
  dpy_no:string,
  dpy_lno:string,
  dpy_ymd:string,
  dpy_uriage_ymd:string
}

/**
 * 販売実績情報検索 API レスポンス
 * @property tokuisaki_nm 得意先略名(漢字)
 * @property tokuisaki_cod 得意先コード
 * @property syohin_nm 商品名(カナ漢字)
 * @property syohin_ryo 商品規格容量名(カナ漢字)
 * @property hanbai_nm 販売数
 * @property dpy_bno 伝票部No.
 * @property dpy_kno_gb 伝票課No.(外部)
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property uriage_day 売上計上年月日
 * @property nabu_id 納品可否判断情報内部ID
 */
export type GetResponse = {
  lst_shoki_inf:Array<SPSaleAchiveList>
  nabu_id:string
} & ResponseBase

export type SPSaleAchiveList={
  tokuisaki_nm:string,
  tokuisaki_cod:string,
  syohin_nm:string,
  syohin_ryo:string,
  hanbai_nm:string,
  dpy_bno:string,
  dpy_kno_gb:string,
  dpy_no:string,
  dpy_lno:string,
  uriage_day:string,
  nabu_id:string,
}
