package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.PatientIDResult;
import com.collaboportal.spnohin.model.PatientIDListRequestParameter;

public interface PatientIDListService {

	/*
	 * 患者ID情報一覧検索メソッド
	 * 
	 * @param param 患者ID情報一覧検索パラメータ 
	 * @return PatientIDResult 患者ID情報一覧+総件数
	 */
    PatientIDResult getPatientIDList(PatientIDListRequestParameter param);

}
