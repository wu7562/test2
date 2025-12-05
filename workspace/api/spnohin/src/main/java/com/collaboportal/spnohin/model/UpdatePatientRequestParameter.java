package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePatientRequestParameter {

    /** コンストラクタ */
    public UpdatePatientRequestParameter(String knjjh_id, String knjjh_iryokikan_dcf, String knjjh_iryokikan_mei,
        String ishi_mei, String shinryoka_mei, String knjjh_initial, String pt_id_for_hco, String knjjh_sex, 
        String knjjh_weight, String knjjh_birthday, String kensa_1_mei, String kensa_1_umu, String kensa_2_mei,
        String kensa_2_umu, String sesshuzumi_wakuchin_mei, String sesshuzumi_wakuchin_umu, String chiryoreki_mei,
        String chiryoreki_umu, String toyo_shoho_start_ymd, String toyo_shoho_su, String toyo_shoho_ryo,
        String biko_1, String biko_2, String biko_3, String biko_4, String biko_5, String user_id) {
            
            this.knjjh_id = knjjh_id;
            this.knjjh_iryokikan_dcf = knjjh_iryokikan_dcf;
            this.knjjh_iryokikan_mei = knjjh_iryokikan_mei;
            this.ishi_mei = ishi_mei;
            this.shinryoka_mei = shinryoka_mei;
            this.knjjh_initial = knjjh_initial;
            this.pt_id_for_hco = pt_id_for_hco;
            this.knjjh_sex = knjjh_sex;
            this.knjjh_weight = knjjh_weight;
            this.knjjh_birthday = knjjh_birthday;
            this.kensa_1_mei = kensa_1_mei;
            this.kensa_1_umu = kensa_1_umu;
            this.kensa_2_mei = kensa_2_mei;
            this.kensa_2_umu = kensa_2_umu;
            this.sesshuzumi_wakuchin_mei = sesshuzumi_wakuchin_mei;
            this.sesshuzumi_wakuchin_umu = sesshuzumi_wakuchin_umu;
            this.chiryoreki_mei = chiryoreki_mei;
            this.chiryoreki_umu = chiryoreki_umu;
            this.toyo_shoho_start_ymd = toyo_shoho_start_ymd;
            this.toyo_shoho_su = toyo_shoho_su;
            this.toyo_shoho_ryo = toyo_shoho_ryo;
            this.biko_1 = biko_1;
            this.biko_2 = biko_2;
            this.biko_3 = biko_3;
            this.biko_4 = biko_4;
            this.biko_5 = biko_5;
    }

    /** 患者ID 半角英数ｶﾅ記号 */
    @NotNull
    @NotBlank
    private final String knjjh_id;

    /** 企画ID (JWT) */
    private String kkk_id;

    /** 医療機関DCFコード */
    @Pattern(regexp = Message.VALIDATION_ALPHA_NUMERIC)
    private final String knjjh_iryokikan_dcf;

    /** 医療機関名 */
    private final String knjjh_iryokikan_mei;

    /** 医師名 */
    private final String ishi_mei;

    /** 診療科名 */
    private final String shinryoka_mei;

    /** 患者イニシャル */
    private final String knjjh_initial;

    /** 院内識別番号 */
    private final String pt_id_for_hco;

    /** 性別 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String knjjh_sex;

    /** 体重 */
    @Pattern(regexp = Message.VALIDATION_HALF_BYTES_STRING)
    private final String knjjh_weight;

    /** 生年月日 yyyyMMdd */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String knjjh_birthday;

    /** 検査名1 */
    private final String kensa_1_mei;

    /** 検査名1有無 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String kensa_1_umu;

    /** 検査名2 */
    private final String kensa_2_mei;

    /** 検査名2有無 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String kensa_2_umu;

    /** 接種済みワクチン */
    private final String sesshuzumi_wakuchin_mei;

    /** 接種済みワクチン有無 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String sesshuzumi_wakuchin_umu;

    /** 治療歴 */
    private final String chiryoreki_mei;

    /** 治療歴有無 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String chiryoreki_umu;

    /** 投与（処方）開始予定日 yyyyMMdd */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String toyo_shoho_start_ymd;

    /** 投与（処方）数 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String toyo_shoho_su;

    /** 投与（処方）量 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String toyo_shoho_ryo;

    /** 備考1 */
    private final String biko_1;

    /** 備考2 */
    private final String biko_2;
    
    /** 備考3 */
    private final String biko_3;
    
    /** 備考4 */
    private final String biko_4;
    
    /** 備考5 */
    private final String biko_5;

    /** ユーザID (JWT) */
    private String user_id;
}
