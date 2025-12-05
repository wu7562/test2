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
public class CompanyList implements Serializable {

    /** 会社No. */
    private String ksh_cod;

    /** 会社名 */
    private String ksh_nm;

    /** 変更可否 */
    private String hnk_flg;

    /** デフォルト表示有無 */
    private String def_flg;
}
