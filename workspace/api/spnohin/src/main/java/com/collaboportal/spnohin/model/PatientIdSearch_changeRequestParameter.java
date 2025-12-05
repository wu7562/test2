package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class PatientIdSearch_changeRequestParameter {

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

    /** 得意先コード */
    @NotNull
    @NotBlank
    private final String tokui_cod;

    /** 処方元医療機関DCFコード */
    @NotNull
    @NotBlank
    private final String syoho_cod;

    /** コンストラクタ */
    public PatientIdSearch_changeRequestParameter(String kanja_id, String kikaku_id, String tokui_cod,
            String syoho_cod) {
        this.kanja_id = kanja_id;
        this.kikaku_id = kikaku_id;
        this.tokui_cod = tokui_cod;
        this.syoho_cod = syoho_cod;
    }
}