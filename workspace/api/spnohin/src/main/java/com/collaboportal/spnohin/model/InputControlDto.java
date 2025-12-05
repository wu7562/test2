package com.collaboportal.spnohin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InputControlDto {
    /**
     * 項目ID
     */
    private String komokuId;

    /**
     * 入力可否フラグ
     */
    private boolean inputEnabled;
}
