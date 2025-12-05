package com.collaboportal.spnohin.model;

import lombok.Getter;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
public class DrugGetRequestParameter {

    /** 企画ID */
    @NotNull
    @NotBlank
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private final String pre_kikaku_id;

    /** コンストラクタ */
    public DrugGetRequestParameter(String pre_kikaku_id) {
        this.pre_kikaku_id = pre_kikaku_id;
    }
}