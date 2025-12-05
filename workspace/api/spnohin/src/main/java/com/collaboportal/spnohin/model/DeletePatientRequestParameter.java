package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeletePatientRequestParameter {

    /** コンストラクタ */
    public DeletePatientRequestParameter(String knjjh_id, String kkk_id, String user_id) {
        this.knjjh_id = knjjh_id;
    }

    /** 患者ID */
    @NotNull
    @NotBlank
    private final String knjjh_id; 

    /** 企画ID (JWT) */
    private String kkk_id;

    /** ユーザID (JWT) */
    private String user_id;
}
