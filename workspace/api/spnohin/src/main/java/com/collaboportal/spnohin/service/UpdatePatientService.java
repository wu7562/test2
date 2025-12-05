package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.UpdatePatientRequestParameter;

public interface UpdatePatientService {

    /** 
     * 患者ID情報更新メソッド
     * 
     * @param param 患者ID情報更新パラメータ
     */
    void updatePatient(UpdatePatientRequestParameter param);
}
