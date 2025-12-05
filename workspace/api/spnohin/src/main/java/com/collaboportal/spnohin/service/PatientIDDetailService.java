package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.PatientIDDetail;
import com.collaboportal.spnohin.model.PatientIDDetailRequestParameter;

public interface PatientIDDetailService {

	/*
	 * 患者ID情報詳細表示メソッド
	 * 
	 * @param param 患者ID情報詳細検索パラメータ 
	 * @return PatientIDDetail 患者ID情報詳細
	 */
    PatientIDDetail getPatientIDDetail(PatientIDDetailRequestParameter param);
}
