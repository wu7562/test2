package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckPatientRequestParameter {

    public CheckPatientRequestParameter(String knjjh_id, String kkk_id) {
        this.knjjh_id = knjjh_id;
        this.kkk_id = kkk_id;
    }

    /** 患者ID */
    private String knjjh_id;

    /** 企画ID */
    private String kkk_id;
}
