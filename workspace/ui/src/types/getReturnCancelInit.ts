import { ResponseBase } from "./http";

/**
 * 受注取消・返品画面初期表示取得 API リクエスト
 * @property nohinkahi_id 納品可否判断情報内部ID
 * @property dpy_bno 伝票部No.
 * @property dpy_kno_gb 伝票課No.(外部)
 * @property dpy_no 伝票No.
 * @property dpy_lno 伝票行No.
 * @property dpy_ymd 伝票年月日
 * @property dpy_uriage_ymd 売上計上年月日
 */
export type GetRequest={
    nohinkahi_id: string
    dpy_bno: string
    dpy_kno_gb: string
    dpy_no: string
    dpy_lno: string
    dpy_ymd: string
    dpy_uriage_ymd: string
}

/**
 * 受注取消・返品画面初期表示情報取得 API レスポンス
 * @property del_re_inf 受注取消返品情報
 */
export type GetResponse ={
    del_re_inf:Array<CancelReturnInfo>
} & ResponseBase

/**
 * 受注取消返品情報
 * @property tok_nm 納品先施設名
 * @property tok_cod 納品先得意先コード
 * @property seihin_nm 製品名
 * @property kikaku_ryo 規格/容量
 * @property kanja_id 患者ID
 * @property shoho_iryo_nm 処方元医療機関名
 * @property shinryoka_nm 診療科名
 * @property ishi_nm 医師名
 * @property nohin_day 納品予定日（希望納期）
 * @property shiten_tanto_nm スズケン支店名・担当者名
 * @property chumon_nm 注文数
 * @property tokuisaki_nm 得意先略名(漢字)
 * @property tokuisaki_cod 得意先コード
 * @property syohin_nm 商品名(カナ漢字)
 * @property syohin_ryo 商品規格容量名(カナ漢字)
 * @property uriage_day 売上計上年月日
 * @property denpyo_bango 伝票番号
 * @property eigyobu_nm 担当営業部
 * @property shiten_nm 担当支店
 * @property tanto_nm 担当者名
 * @property hanbai_nm 販売数
 * @property henpin_ryo 返品数
 * @property henpin_status 返品ステータス
 * @property torikeshi_ryo 受注取消数
 * @property torikeshi_status 受注取消ステータス
 */
export type CancelReturnInfo={
    tok_nm:string
    tok_cod:string
    seihin_nm:string
    kikaku_ryo:string
    kanja_id:string
    shoho_iryo_nm:string
    shinryoka_nm:string
    ishi_nm:string
    nohin_day:string
    shiten_tanto_nm:string
    chumon_nm:string
    tokuisaki_nm:string
    tokuisaki_cod:string
    syohin_nm:string
    syohin_ryo:string
    uriage_day:string
    denpyo_bango:string
    eigyobu_nm:string
    shiten_nm:string
    tanto_nm:string
    hanbai_nm:string
    henpin_ryo:string
    henpin_status:string
    torikeshi_ryo:string
    torikeshi_status:string
}