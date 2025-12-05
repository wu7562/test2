package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.PatientIDDetail;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientIDDetailResponseBody extends BaseResponseBody {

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

    /**
     * コンストラクタ 
     * entityをResponseBodyに詰め替える
     */
    public PatientIDDetailResponseBody(PatientIDDetail result){ 
        this.knjjh_id = result.getKnjjh_id();
        this.knjjh_iryokikan_mei = result.getKnjjh_iryokikan_mei();
        this.knjjh_iryokikan_dcf = result.getKnjjh_iryokikan_dcf();
        this.shinryoka_mei = result.getShinryoka_mei();
        this.ishi_mei = result.getIshi_mei();
        this.pt_id_for_hco = result.getPt_id_for_hco();
        this.knjjh_initial = result.getKnjjh_initial();
        this.knjjh_sex = result.getKnjjh_sex();
        this.knjjh_birthday = result.getKnjjh_birthday();
        this.knjjh_weight = result.getKnjjh_weight();
        this.kensa_1_mei = result.getKensa_1_mei();
        this.kensa_1_umu = result.getKensa_1_umu();
        this.kensa_2_mei = result.getKensa_2_mei();
        this.kensa_2_umu = result.getKensa_2_umu();
        this.sesshuzumi_wakuchin_mei = result.getSesshuzumi_wakuchin_mei();
        this.sesshuzumi_wakuchin_umu = result.getSesshuzumi_wakuchin_umu();
        this.chiryoreki_mei = result.getChiryoreki_mei();
        this.chiryoreki_umu = result.getChiryoreki_umu();
        this.toyo_shoho_start_ymd = result.getToyo_shoho_start_ymd();
        this.toyo_shoho_su = result.getToyo_shoho_su();
        this.toyo_shoho_ryo = result.getToyo_shoho_ryo();
        this.biko_1 = result.getBiko_1();
        this.biko_2 = result.getBiko_2();
        this.biko_3 = result.getBiko_3();
        this.biko_4 = result.getBiko_4();
        this.biko_5 = result.getBiko_5();
    }
}
