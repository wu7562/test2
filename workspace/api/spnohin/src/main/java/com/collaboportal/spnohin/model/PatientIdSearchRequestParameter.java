package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class PatientIdSearchRequestParameter {

    /** 患者ID */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private final String kanja_id;

    /** 企画ID */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String kikaku_id;

    /** コンストラクタ */
    public PatientIdSearchRequestParameter(String kanja_id, String kikaku_id) {
        this.kanja_id = kanja_id;
        this.kikaku_id = kikaku_id;
    }
}