package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.PatientSalesInfRequestParameter;
import com.collaboportal.spnohin.model.PatientSalesInfResponseBody;
import com.collaboportal.spnohin.service.PatientSalesInfService;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientSalesInf;

import com.collaboportal.spnohin.service.PatientSalesInfService.NabuIdFoundException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 患者ID検索APIのコントローラークラス
 */
@RestController
@RequestMapping("/api")
public class PatientSalesInfController {

	/** サービス */
	private final PatientSalesInfService patientSalesInfService;

	/** コンストラクタ */
	public PatientSalesInfController(PatientSalesInfService patientSalesInfService) {
		this.patientSalesInfService = patientSalesInfService;
	}

	/**
	 * 患者ID入力画面にて販売実績を初期表示
	 * 
	 * @param param パラメータ
	 *
	 * @return PatientSalesInfResponseBody マッピング用レスポンスボディ
	 */
	@GetMapping("/kanja_inf_init")
	public PatientSalesInfResponseBody getPatientSalesInf(@Valid PatientSalesInfRequestParameter param) {

		try {
			// サービスを呼び出す
			CList<PatientSalesInf> result = patientSalesInfService.getPatientSalesInf(param);
			// 正常系(200)のレスポンスを返す
			return new PatientSalesInfResponseBody(result);

		} catch (NabuIdFoundException e) {
			// 例外から nabu_id を取り出し、220エラーのレスポンスを返す
			return new PatientSalesInfResponseBody("220", e.getNabuId());
		}
	}
}