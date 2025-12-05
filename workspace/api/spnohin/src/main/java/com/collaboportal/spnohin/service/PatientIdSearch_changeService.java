package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.PatientIdSearch_change;
import com.collaboportal.spnohin.model.PatientIdSearch_changeRequestParameter;

public interface PatientIdSearch_changeService {
    /**
     * 患者ID検索_前回判定状況
     * 
     * @param param 患者ID検索_前回判定状況パラメータ
     * 
     * @return PatientIdSearc_changehResult マッピング用レスポンスボディ
     */
    PatientIdSearch_change getPatientIdSearch_change(PatientIdSearch_changeRequestParameter param);
}
