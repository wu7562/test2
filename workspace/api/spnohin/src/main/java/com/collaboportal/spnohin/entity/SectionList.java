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
public class SectionList implements Serializable {

    /** 課No */
    private String ka_cod;

    /** 課名 */
    private String ka_nm;

    /** 変更可否 */
    private String hnk_flg;

    /** デフォルト表示有無 */
    private String def_flg;
}
