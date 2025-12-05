package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class PatientSalesInfResult implements Serializable {

    /** nabu_idが見つかったかどうか */
    private boolean hasNabuId;

    /** 初期表示情報 */
    private List<PatientSalesInf> lst_shoki_inf;
}
