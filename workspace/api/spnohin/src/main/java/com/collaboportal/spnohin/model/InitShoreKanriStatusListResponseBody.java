package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.BranchList;
import com.collaboportal.spnohin.entity.CompanyList;
import com.collaboportal.spnohin.entity.SalesDepartmentList;
import com.collaboportal.spnohin.entity.SectionList;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InitShoreKanriStatusListResponseBody extends BaseResponseBody {

    /** 会社情報 */
    private CompanyList lst_ksh_inf;

    /** 営業部情報 */
    private SalesDepartmentList lst_bu_inf;

    /** 支店情報 */
    private BranchList lst_stn_inf;

    /** 課情報 */
    private SectionList lst_ka_inf;
}
