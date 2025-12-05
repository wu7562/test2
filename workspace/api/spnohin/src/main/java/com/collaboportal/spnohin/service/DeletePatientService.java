package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DeletePatientRequestParameter;

public interface DeletePatientService {

    /** 
     * 患者ID情報削除メソッド
     * 
     * @param param 患者ID情報削除パラメータ
     */
    void deletePatient(DeletePatientRequestParameter param);
}
