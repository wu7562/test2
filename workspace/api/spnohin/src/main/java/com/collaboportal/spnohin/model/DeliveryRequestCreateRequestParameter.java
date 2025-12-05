package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.*;
import lombok.Data;

import com.collaboportal.common.utils.Message;

/**
 * 納品可否依頼入力 リクエストDTO
 */
@Data
public class DeliveryRequestCreateRequestParameter {

    /** 1. 企画ID（必須／全半角混在） */
    @NotNull
    @NotBlank
    private String kikaku_id;

    /** 2. 患者ID（必須／半角文字） */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String knjjh_id;

    /** 3. 処方元医療機関名（全角） */
    private String shoho_moto_iryokikan_mei;

    /** 4. 処方元医療機関DCFコード（半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String shoho_moto_dcf_cod;

    /** 5. 診療科名（任意／全半角混在） */
    private String shinryoka_mei;

    /** 6. 医師名（任意／全角文字） */
    private String ishi_mei;

    /** 7. 内部商品コード（必須／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nb_syhcd_new;

    /** 8. JANコード（任意／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String jan_cod;

    /** 9. 製品名（任意／全半角混在） */
    private String seihin_mei;

    /** 10. 規格／容量（任意／全半角混在） */
    private String kikaku_yoryo;

    /** 11. 注文数（必須／1以上の整数／半角数字） */
    @NotNull
    private Integer toyo_vial_count;

    /** 12. 受注日（必須／日付／yyyymmdd／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String juhachu_ymd;

    /** 13. 納品予定日（希望納期／任意／日付／yyyymmdd／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String kibo_shoho_yotei_ymd;

    /** 14. 投与(処方)予定日（任意／日付／yyyymmdd／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String toyo_yotei_ymd;

    /** 15. 納品先得意先コード（必須／半角数字） */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String tok_cod;

    /** 16. スズケン支店・担当者名（任意／全半角混在） */
    private String shiten_tanto_mei;

    /** 17. 電話番号（任意／半角英数字記号） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String tok_tel_no;

    /** 18. FAX番号（任意／半角英数字記号） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String tok_fax_no;

    /** 19. エンドユーザー施設名（任意／全半角混在） */
    private String endoyuza_shisetsu_mei;

    /** 20. 可否判断における補足（任意／全半角混在） */
    private String nohin_kahi_handan_kekka_hosoku;

    /** 21. 備考1（任意／全半角混在） */
    private String biko1;

    /** 22. 備考2（任意／全半角混在） */
    private String biko2;

    /** 23. 備考3（任意／全半角混在） */
    private String biko3;

    /** 24. 備考4（任意／全半角混在） */
    private String biko4;

    /** 25. 備考5（任意／全半角混在） */
    private String biko5;

    /** 26. 初回or2回目区分（任意／半角数字／1=初回, 2=2回目以降） */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String shokai_or_nikaime_kbn;

    /** 判定結果 */
    private Integer nohin_kahi_handan_kekka;

    /** ユーザID (JWT) */
    private String user_id;
}
