package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class InitShoreKanriStatusListRequestParameter {

    /** 役割コード */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String job_cod;

    /** 本部フラグ */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String head_quarters_Flag;

    /** ユーザID */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String user_id;
}
