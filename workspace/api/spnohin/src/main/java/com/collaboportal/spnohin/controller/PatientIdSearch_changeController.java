package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.PatientIdSearch_changeRequestParameter;

import com.collaboportal.spnohin.entity.PatientIdSearch_change;
import com.collaboportal.spnohin.model.PatientIdSearch_changeResponseBody;
import com.collaboportal.spnohin.service.PatientIdSearch_changeService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 患者ID検索APIのコントローラークラス
 */
@RestController
@RequestMapping("/api")
public class PatientIdSearch_changeController {

	/** サービス */
	private final PatientIdSearch_changeService patientIdSearch_changeService;

	/** コンストラクタ */
	public PatientIdSearch_changeController(PatientIdSearch_changeService patientIdSearch_changeService) {
		this.patientIdSearch_changeService = patientIdSearch_changeService;
	}

	/**
	 * 患者ID検索_前回判定状況
	 *
	 * @param Params バリデーションが適用されるリクエストパラメータ
	 * 
	 * @return
	 */
	@GetMapping("/nohin_count_search")
	public PatientIdSearch_changeResponseBody getPatientIdSearch_change(
			@Valid PatientIdSearch_changeRequestParameter param) {

		// サービスを呼び出す
		PatientIdSearch_change result = patientIdSearch_changeService.getPatientIdSearch_change(param);

		return new PatientIdSearch_changeResponseBody(result.getStatus(), result.getKanja_id());
	}
}