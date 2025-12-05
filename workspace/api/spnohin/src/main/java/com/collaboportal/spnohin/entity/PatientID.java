package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data; 

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientID implements Serializable{
    
    /** 患者ID */
    private String knjjh_id;

    /** 登録日 */
    private String trk_ymd;

    /** 削除状態 */
    private String knjjh_dlt_fg;

    /** 医療機関名 */
    private String knjjh_iryokikan_mei;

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

    /** 投与（処方）開始予定日 */
    private String toyo_shoho_start_ymd;

    /** 投与（処方）数 */
    private String toyo_shoho_su;

    /** 投与（処方）量 */
    private String toyo_shoho_ryo;
}
