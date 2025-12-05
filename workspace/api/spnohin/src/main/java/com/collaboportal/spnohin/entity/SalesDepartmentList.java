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
public class SalesDepartmentList implements Serializable {

    // 部No
    private String bu_cod;

    // 部名
    private String bu_nm;

    /** 変更可否 */
    private String hnk_flg;

    /** デフォルト表示有無 */
    private String def_flg;
}
