package com.collaboportal.spnohin.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DrugGetList implements Serializable {

    /** 商品名 */
    private String syh_nm;

    /** 商品企画容量名 */
    private String syh_cap;

    /** 内部商品コード */
    private String naibu_syh_cod;

    /** JANコード */
    private String jan_cod;

    /** 変更可否 */
    private String hnk_flg;

    /** デフォルト表示有無 */
    private String def_flg;
}