package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.model.PatientIDListRequestParameter;
import com.collaboportal.spnohin.entity.PatientIDResult;
import com.collaboportal.spnohin.repository.PatientIDListMapper;

@Service
public class PatientIDListServiceImpl implements PatientIDListService {

	private final PatientIDListMapper patientIDListMapper;

	public PatientIDListServiceImpl(PatientIDListMapper patientIDListMapper) {
		this.patientIDListMapper = patientIDListMapper;
	}

	@Override
	public PatientIDResult getPatientIDList(PatientIDListRequestParameter param) {
		
		// クエリ実行、患者ID情報一覧と総件数を取得、0件ハンドリング
		List<PatientIDResult> patientIDResult = patientIDListMapper.getPatientIDList(param).handleNotFound();

		// 1件のみ返ってくるはずなので、get(0)
		return patientIDResult.get(0);
	}
}
