package com.collaboportal.spnohin.controller;

//import org.springframework.beans.factory.annotation.Qualifier;
import com.collaboportal.spnohin.model.PatientIdSearchRequestParameter;
import com.collaboportal.spnohin.model.PatientIdSearchResponseBody;
import com.collaboportal.spnohin.service.PatientIdSearchService;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientIdSearch;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 患者ID検索APIのコントローラークラス
 */
@RestController
@RequestMapping("/api")
public class PatientIdSearchController {

	/** サービス */
	private final PatientIdSearchService patientIdSearchService;

	/** コンストラクタ */
	public PatientIdSearchController(PatientIdSearchService patientIdSearchService) {
		this.patientIdSearchService = patientIdSearchService;
	}

	/**
	 * 患者ID検索
	 *
	 * @param Params バリデーションが適用されるリクエストパラメータ
	 * 
	 * @return
	 */
	@GetMapping("/nohin_init")
	public PatientIdSearchResponseBody getPatientIdSearch(@Valid PatientIdSearchRequestParameter param) {

		try {
			// サービスを呼び出す
			CList<PatientIdSearch> result = patientIdSearchService.getPatientIdSearch(param);

			return new PatientIdSearchResponseBody(result);
		} catch (CommonException e) {
			return new PatientIdSearchResponseBody(e.getNbErrCod(), e.getErrMsg(), e.getErrLevel());
		}
	}
}