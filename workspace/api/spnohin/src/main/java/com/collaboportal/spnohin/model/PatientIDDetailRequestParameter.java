package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientIDDetailRequestParameter {

    /** コンストラクタ */
    public PatientIDDetailRequestParameter(String knjjh_id, String kkk_id) {
        this.knjjh_id = knjjh_id;
    }

    /** 患者ID */
	private final String knjjh_id;

    /** 企画ID (JWT) */
	private  String kkk_id;
}
