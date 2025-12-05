package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
// 受注取消・返品画面
public class ReturnCancel_Init implements Serializable {

    /** 納品可否判断情報内部ID */
    private String nohinID;


    /** 納品先施設名← */
    private String tok_nm;

    /** 納品先得意先コード */
    private String tok_cod;

    /** 製品名 */
    private String seihin_nm;

    /** 規格/容量 */
    private String kikaku_ryo;

    /** 患者ID */
    private String kanja_id;

    /** 処方元医療機関名 */
    private String shoho_iryo_nm;

    /** 診療科名 */
    private String shinryoka_nm;

    /** 医師名 */
    private String ishi_nm;

    /** 納品予定日（希望納期） */
    private String nohin_day;

    /** スズケン支店名・担当者名 */
    private String shiten_tanto_nm;

    /** 注文数 */
    private String chumon_nm;

    /** 得意先略名(漢字) */
    private String tokuisaki_nm;

    /** 得意先コード */
    private String tokuisaki_cod;

    /** 商品名(カナ漢字) */
    private String syohin_nm;

    /** 商品規格容量名(カナ漢字) */
    private String syohin_ryo;

    /** 売上計上年月日 */
    private String uriage_day;

    /** 伝票年月日 */
    private String dpy_ymd;

    /** 伝票番号 */
    private String denpyo_bango;

    /** 伝票行No. */
    private String dpy_lno;

    /** 担当営業部 */
    private String eigyobu_nm;

    /** 担当支店 */
    private String shiten_nm;

    /** 担当者名 */
    private String tanto_nm;

    /** 販売数 */
    private String hanbai_nm;
    
    /** 返品数量 */
    private String henpin_ryo;

    /** 受注取消数 */
    private String torikeshi_ryo;

    /** 受注取消ステータス */
    private String torikeshi_status;

    /** 返品ステータス */
    private String henpin_status;
}