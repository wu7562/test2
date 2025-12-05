package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.*;
import lombok.Data;

import com.collaboportal.common.utils.Message;

/**
 * 納品可否依頼内容修正API リクエストDTO
 */
@Data
public class UpdateDeliveryRequestRequestParameter {

    /** 1. 納品可否判断情報内部ID（必須／半角英数_-） */
    @NotNull
    @NotBlank
    private String nohinkahi_joho_id;

    /** 2. 処方元医療機関名（任意） */
    private String shoho_moto_iryokikan_mei;

    /** 3. 処方元医療機関DCFコード（任意） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String shoho_moto_dcf_cod;

    /** 4. 診療科名（任意） */
    private String shinryoka_mei;

    /** 5. 医師名（任意／全角） */
    private String ishi_mei;

    /** 6. 内部商品コード（任意／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nb_syhcd_new;

    /** 7. JANコード（任意／半角数字） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String jan_cod;

    /** 8. 製品名（任意） */
    private String seihin_mei;

    /** 9. 規格／容量（任意） */
    private String kikaku_yoryo;

    /** 10. 注文数（任意だが指定時は1以上） */
    @NotNull
    private Integer toyo_vial_count;

    /** 11. 受発注日（任意／yyyymmdd） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String juhachu_ymd;

    /** 12. 納品予定日（希望納期／任意／yyyymmdd） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String kibo_shoho_yotei_ymd;

    /** 13. 投与(処方)予定日（任意／yyyymmdd） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String toyo_yotei_ymd;

    /** 14. 納品先得意先コード（任意／半角数字） */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String tok_cod;

    /** 15. スズケン支店・担当者名（任意） */
    private String shiten_tanto_mei;

    /** 16. 電話番号（任意／半角英数字記号） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String tok_tel_no;

    /** 17. FAX番号（任意／半角英数字記号） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String tok_fax_no;

    /** 18. エンドユーザー施設名（任意） */
    private String endoyuza_shisetsu_mei;

    /** 19. 可否判断における補足（任意） */
    private String nohin_kahi_handan_kekka_hosoku;

    /** 20-24. 備考1～5（任意） */
    private String biko1;
    private String biko2;
    private String biko3;
    private String biko4;
    private String biko5;

    /** 25. 初回or2回目区分（任意／1|2） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String shokai_or_nikaime_kbn;

    /** ユーザID (JWT) */
    private String user_id;
}
