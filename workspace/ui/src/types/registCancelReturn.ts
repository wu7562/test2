import { ResponseBase } from './http'

/**受注取消・返品登録 API リクエスト
 * @property dpy_bno 伝票部No.
 * @property dpy_kno_gb 伝票課No.（外部）
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property dpy_ymd 伝票年月日
 * @property dpy_uriage_ymd 売上計上年月日
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 * @property sousa_kbn 操作区分
 * @property torikeshi_su 受注取消数量
 * @property torikeshi_flg 受注取消フラグ
 * @property henpin_suryo 返品数量
 * @property henpin_flg 全返品フラグ
 */

export type PostRequest ={
    dpy_bno:string
    dpy_kno_gb:string
    dpy_no:string
    dpy_lno:string
    dpy_ymd:string
    dpy_uriage_ymd:string
    nohinkahi_joho_id:string
    sousa_kbn:string
    torikeshi_su:string
    torikeshi_flg:string
    henpin_suryo:string
    henpin_flg:string
}

/**
 * 受注取消・返品登録 API レスポンス
 */
export type PostResponse = ResponseBase