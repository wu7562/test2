package com.collaboportal.spnohin.entity;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitShoreKanriStatusListResult implements Serializable {

    /** 会社情報 */
    private CompanyList lst_ksh_inf;

    /** 営業部情報 */
    private SalesDepartmentList lst_bu_inf;

    /** 支店情報 */
    private BranchList lst_stn_inf;

    /** 課情報 */
    private SectionList lst_ka_inf;

    /** コンストラクタ */
    public InitShoreKanriStatusListResult() {
        lst_ksh_inf = new CompanyList();
        lst_bu_inf = new SalesDepartmentList();
        lst_stn_inf = new BranchList();
        lst_ka_inf = new SectionList();
    }
}

