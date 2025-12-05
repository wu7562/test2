package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.entity.PatientIdSearch;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.model.PatientIdSearchRequestParameter;
import com.collaboportal.spnohin.repository.PatientIdSearchMapper;

@Primary
@Service
public class PatientIdSearchServiceImpl implements PatientIdSearchService {

	/** 患者ID検索マッパー */
	private final PatientIdSearchMapper patientIdSearchMapper;

	/** コンストラクタ */
	public PatientIdSearchServiceImpl(PatientIdSearchMapper patientIdSearchMapper) {
		this.patientIdSearchMapper = patientIdSearchMapper;
	}

	/**
	 * 患者ID検索
	 * 
	 * @param param 患者ID検索パラメータ
	 * 
	 * @return PatientIdSearchResult マッピング用レスポンスボディ
	 */

	@Override
	public CList<PatientIdSearch> getPatientIdSearch(PatientIdSearchRequestParameter param) {

		// クエリを呼び出す
		CList<PatientIdSearch> resultList = patientIdSearchMapper.getPatientIdSearch(param);

		resultList.handleNotFound();

		return resultList;
	}
}
