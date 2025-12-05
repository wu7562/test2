package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitRequestParameter;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitResponseBody;

public interface PatientConnectionCandidatesInitService {

    /**
     * 患者紐付け候補初期表示処理
     *
     * @param param リクエストパラメータ
     * @return PatientConnectionCandidatesInitResponseBody レスポンスボディ
     */
    PatientConnectionCandidatesInitResponseBody patientConnectionCandidatesInit(PatientConnectionCandidatesInitRequestParameter param);
}