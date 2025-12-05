package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DcfSearch implements Serializable {

    /** 処方元医療機関名 */
    private String pre_nm;

    /** 住所 */
    private String pre_adr;

    /** 電話番号 */
    private String pre_tel_no;

    /** DCFコード */
    private String pre_dcf_cod;

    /** 正式施設名 */
    private String pre_ful_nm;
}
