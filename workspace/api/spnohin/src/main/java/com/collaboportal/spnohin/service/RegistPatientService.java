package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.RegistPatientRequestParameter;

public interface RegistPatientService {

    /**
     * 患者ID情報登録メソッド
     * 
     * @param param 患者ID情報登録パラメータ
     */
    void registPatient(RegistPatientRequestParameter param);
}
