package com.collaboportal.spnohin.entity;

import lombok.Data;

@Data
public class MsSysInputControl {
    /**
     * 項目ID
     */
    private String komokuId;

    /**
     * 入力可否フラグ
     */
    private boolean isInputEnabled;
}
