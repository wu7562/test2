package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;

import lombok.Data;

@Data
public class InputControlParameter {
    /**
     * 画面ID
     */
    @NotEmpty
    private String gamenId;

    /**
     * 企画ID
     */
    @Digits(integer = 5, fraction = 0)
    private Integer kikakuId;
}
