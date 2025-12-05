package com.collaboportal.spnohin.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrugGet implements Serializable {

    /** 商品名 */
    private String syh_nm;

    /** 商品企画容量名 */
    private String syh_cap;

    /** 内部商品コード */
    private String naibu_syh_cod;

    /** JANコード */
    private String jan_cod;
}