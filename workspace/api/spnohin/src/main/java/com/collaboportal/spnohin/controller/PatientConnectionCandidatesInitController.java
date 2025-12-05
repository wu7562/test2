package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitRequestParameter;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitResponseBody;
import com.collaboportal.spnohin.service.PatientConnectionCandidatesInitService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 患者紐付け候補 初期表示APIのコントローラークラス
 */
@RestController
@RequestMapping("/api")
public class PatientConnectionCandidatesInitController {

	/** サービス */
	private final PatientConnectionCandidatesInitService patientConnectionCandidatesInitService;

	/** コンストラクタ */
	public PatientConnectionCandidatesInitController(
			PatientConnectionCandidatesInitService patientConnectionCandidatesInitService) {
		this.patientConnectionCandidatesInitService = patientConnectionCandidatesInitService;
	}

	/**
	 * 患者紐付け候補 初期表示
	 *
	 * @param param バリデーションが適用されるリクエストパラメータ
	 * @return 患者紐付け候補レスポンス
	 */
	@GetMapping("/patient_connection_candidates_init")
	public PatientConnectionCandidatesInitResponseBody patientConnectionCandidatesInit(
			@Valid PatientConnectionCandidatesInitRequestParameter param) {
		// サービスを呼び出す
		return patientConnectionCandidatesInitService.patientConnectionCandidatesInit(param);
	}
}
