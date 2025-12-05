package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 納品可否判断入力（決定） リクエストDTO
 * 抽出条件：内部情報ID
 * 更新項目：納品可否判断結果／依頼先への連絡
 */
@Data
public class DecideDeliveryRequestParameter {

    /** 内部情報ID（必須／半角数字） */
    @NotBlank
    @NotNull
    private String nohinkahi_joho_id;

    /** 納品可否判断結果（必須：1=納品可, 2=差し戻し） */
    @NotNull @Min(1) @Max(2)
    private Integer nohin_kahi_handan_kekka;

    /** 依頼先への連絡（任意） */
    private String iraisakiheno_renraku;

    /** ユーザID (JWT) */
    private String user_id;
}
