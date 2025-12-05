package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.spnohin.entity.PatientIDResult;
import com.collaboportal.spnohin.model.PatientIDListRequestParameter;
import com.collaboportal.spnohin.model.PatientIDListResponseBody;
import com.collaboportal.spnohin.service.PatientIDListService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class PatientIDListController {

	private final PatientIDListService patientIDListservice;

	public PatientIDListController(PatientIDListService patientIDListservice) {
		this.patientIDListservice = patientIDListservice;
	}

	/**
	 * 患者ID情報一覧検索メソッド
	 * 
	 * @param param 患者ID情報一覧検索パラメータ
	 * @param kkkId @KikakuIDアノテーションによりJWTから自動的に注入される企画ID
	 * 
	 * @return PatientIDListResponseBody<List<PatientID>> レスポンスボディ
	 */
	@GetMapping("/patientID_search")
	public PatientIDListResponseBody getPatientIDList(@Valid PatientIDListRequestParameter param, @KikakuID String kkkId) {
		
		param.setKkk_id(kkkId);

		/** サービスを呼び出す */
		PatientIDResult result = patientIDListservice.getPatientIDList(param);

		/** 開始行 */
		Integer sta_row = param.getOffset();

		/** 終了行 */
		Integer end_row = (param.getOffset() + param.getLimit() - 1 >= result.getAll_su())
				? result.getAll_su()
				: param.getOffset() + param.getLimit() - 1;

		return new PatientIDListResponseBody(result.getAll_su(), sta_row, end_row, result.getKnj_inf());
	}
}