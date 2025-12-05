package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data; 

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientIDDetail implements Serializable {

    /** 患者ID */
    private String knjjh_id;

    /** 医療機関名 */
    private String knjjh_iryokikan_mei;

    /** 医療機関DCFコード */
    private String knjjh_iryokikan_dcf;

    /** 診療科名 */
    private String shinryoka_mei;

    /** 医師名 */
    private String ishi_mei;

    /** 院内識別番号 */
    private String pt_id_for_hco;

    /** 患者イニシャル */
    private String knjjh_initial;

    /** 性別 */
    private String knjjh_sex;

    /** 生年月日 */
    private String knjjh_birthday;

    /** 体重 */
    private String knjjh_weight;

    /** 検査名1 */
    private String kensa_1_mei;

    /** 検査名1有無 */
    private String kensa_1_umu;

    /** 検査名2 */
    private String kensa_2_mei;

    /** 検査名2有無 */
    private String kensa_2_umu;

    /** 接種済みワクチン */
    private String sesshuzumi_wakuchin_mei;

    /** 接種済みワクチン有無 */
    private String sesshuzumi_wakuchin_umu;

    /** 治療歴 */
    private String chiryoreki_mei;

    /** 治療歴有無 */
    private String chiryoreki_umu;

    /** 投与（処方）開始予定日 */
    private String toyo_shoho_start_ymd;

    /** 投与（処方）数 */
    private String toyo_shoho_su;

    /** 投与（処方）量 */
    private String toyo_shoho_ryo;

    /** 備考1 */
    private String biko_1;

    /** 備考2 */
    private String biko_2;

    /** 備考3 */
    private String biko_3;

    /** 備考4 */
    private String biko_4;

    /** 備考5 */
    private String biko_5;
}
