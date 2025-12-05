package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.PatientIdSearch;
import com.collaboportal.common.utils.CList;
//import com.collaboportal.spnohin.entity.PatientIdSearchdResult;
import com.collaboportal.spnohin.model.PatientIdSearchRequestParameter;

public interface PatientIdSearchService {
    /**
     * 患者ID検索
     * 
     * @param param 患者ID検索パラメータ
     * @return PatientIdSearchdResult マッピング用レスポンスボディ
     */
    CList<PatientIdSearch> getPatientIdSearch(PatientIdSearchRequestParameter param);
}
