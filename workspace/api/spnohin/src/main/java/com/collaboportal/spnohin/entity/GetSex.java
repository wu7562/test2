package com.collaboportal.spnohin.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetSex implements Serializable {

    /** 性別_値 */
    private String sex_cod;

    /** 性別 */
    private String kanja_sex;
}