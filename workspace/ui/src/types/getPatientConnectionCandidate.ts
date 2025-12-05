import { ResponseBase } from "./http";

/**結合先選択 API リクエスト 
 * @property knjjh_id 患者ID
 * @property dpy_bno 伝票部No
 * @property dpy_kno_gb 伝票課No.(外部)
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property dpy_ymd 伝票年月日
 * @property dpy_uriage_ymd 売上計上年月日
*/
export type GetRequest={
    /**患者ID */
    knjjh_id:string,
    /**伝票部No */
    dpy_bno:string,
    /**伝票課No.(外部) */
    dpy_kno_gb:string,
    /**伝票No. */
    dpy_no:string,
    /**伝票行No. */
    dpy_lno:string,
    /**dpy_ymd 伝票年月日 */
    dpy_ymd:string,
    /**売上計上年月日 */
    dpy_uriage_ymd:string,
}

/**結合先選択 API レスポンス
 * @property nohin_inf 納品先情報
 */
export type GetResponse ={
    /**納品先情報 */
    nohin_inf:Array<NohinListInfo>
}&ResponseBase

/**納品先情報
 * @property uu_id 納品可否判断情報内部ID
 * @property kikan_nm 処方元医療機関名
 * @property shinryo_nm 診療科名
 * @property ishi_nm 医師名
 * @property chumon_jitsu_suryo 注文実数
 * @property hanbai_jitsu_suryo 販売実数量
 * @property nohin_yotei_day 納品予定日（希望納期）
 * @property himozuke_kekka SP品販売実績紐づけ済みステータス
 */
export type NohinListInfo = {
    /**納品可否判断情報内部ID */
    uu_id:string,
    /**処方元医療機関名 */
    kikan_nm:string,
    /**診療科名 */
    shinryo_nm:string,
    /**医師名 */
    ishi_nm:string,
    /**注文実数 */
    chumon_jitsu_suryo:string,
    /**販売実数量 */
    hanbai_jitsu_suryo:string,
    /**納品予定日（希望納期） */
    nohin_yotei_day:string,
    /**SP品販売実績紐づけ済みステータス */
    himozuke_kekka:string,
}