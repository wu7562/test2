package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prefecture implements Serializable {
    /** 都道府県コード */
    private String prf_cod;

    /** 都道府県名 */
    private String prf_nm;
}