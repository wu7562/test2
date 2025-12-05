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
// 患者ID検索(納品可否明細(納品可否依頼入力)画面)
public class PatientIdSearch implements Serializable {

    /** 処方元医療機関名 */
    private String nohin_iryo_nm;

    /** 処方元医療機関DCFコード */
    private String nohin_iryo_cod;

    /** 診療科 */
    private String nohin_shinryo_nm;

    /** 医師名 */
    private String nohin_ishi_nm;

    /** 内部商品コード */
    private String nb_sycd_new;

    /** JANコード */
    private String jan_cod;

    /** 製品名 */
    private String nohin_yaku_nm;

    /** 規格/容量 */
    private String nohin_kkk_ryo;

    /** 納品先得意先コード */
    private String nohin_tokui_cod;

    /** スズケン支店名・担当者名 */
    private String nohin_shiten_tanto;

    /** 電話番号 */
    private String nohin_tokui_tel;

    /** FAX番号 */
    private String nohin_tokui_fax;

    /** エンドユーザー施設名 */
    private String nohin_end_nm;

    /** 備考1 */
    private String nohin_biko1;

    /** 備考2 */
    private String nohin_biko2;

    /** 備考3 */
    private String nohin_biko3;

    /** 備考4 */
    private String nohin_biko4;

    /** 備考5 */
    private String nohin_biko5;

    /** 前回可否判断 */
    private String nohin_zen_kahi;
}