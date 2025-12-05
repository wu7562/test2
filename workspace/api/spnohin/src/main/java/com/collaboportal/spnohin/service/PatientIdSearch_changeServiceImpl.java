package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.entity.PatientIdSearch_change;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.model.PatientIdSearch_changeRequestParameter;
import com.collaboportal.spnohin.repository.PatientIdSearch_changeMapper;

@Primary
@Service
public class PatientIdSearch_changeServiceImpl implements PatientIdSearch_changeService {

	/** 患者ID検索マッパー */
	private final PatientIdSearch_changeMapper patientIdSearch_changeMapper;

	/** コンストラクタ */
	public PatientIdSearch_changeServiceImpl(PatientIdSearch_changeMapper patientIdSearch_changeMapper) {
		this.patientIdSearch_changeMapper = patientIdSearch_changeMapper;
	}

	/**
	 * 患者ID検索_前回判定状況
	 * 
	 * @param param 患者ID検索_前回判定状況パラメータ
	 * 
	 * @return PatientIdSearc_changehResult マッピング用レスポンスボディ
	 */

	@Override
	public PatientIdSearch_change getPatientIdSearch_change(PatientIdSearch_changeRequestParameter param) {

		// クエリを呼び出す
		CList<PatientIdSearch_change> resultList = patientIdSearch_changeMapper.getPatientIdSearch_change(param);

		// 患者IDが空の場合は"初回"と空の患者IDを返す
		if (resultList.isEmpty()) {
			PatientIdSearch_change result = new PatientIdSearch_change();
			result.setStatus("初回");
			result.setKanja_id(null);
			return result;
			// 患者IDにデータが存在する場合は"二回目以降"と患者IDを返す
		} else {
			PatientIdSearch_change result = resultList.get(0);
			result.setStatus("二回目以降");
			return result;
		}
	}
}
