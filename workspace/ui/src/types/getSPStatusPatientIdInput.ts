import { ResponseBase } from "./http";

/**
 * 患者ID登録　API　リクエスト
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 * @property dpy_bno 伝票部No.
 * @property dpy_kno_gb 伝票課No.(外部)
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property dpy_ymd 伝票年月日
 * @property dpy_uriage_ymd 売上計上年月日
 */
export type GetRequest={
    nohinkahi_joho_id:string
    dpy_bno:string
    dpy_kno_gb:string
    dpy_no:string
    dpy_lno:string
    dpy_ymd:string
    dpy_uriage_ymd:string
}

/**
 * 患者ID登録 APIレスポンス
 */
export type GetResponse=ResponseBase