package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.InitCaseInfoService;

import com.collaboportal.spnohin.entity.InitCaseInfo;
import com.collaboportal.spnohin.model.InitCaseInfoRequestParameter;
import com.collaboportal.spnohin.model.InitCaseInfoResponseBody;
import org.springframework.web.bind.annotation.GetMapping;
import javax.validation.Valid;

@RestController
@RequestMapping("/api")
public class InitCaseInfoController {

	/** サービス */
	private final InitCaseInfoService initCaseInfoService;

	/** コンストラクタ */
	public InitCaseInfoController(InitCaseInfoService initCaseInfoService) {
		this.initCaseInfoService = initCaseInfoService;
	}

	/**
	 * 症例情報詳細表示
	 * 
	 * @param param 症例情報詳細表示パラメータ
	 * @return 症例情報詳細表示レスポンスボディ
	 */
	@GetMapping("/caseInfo_init")
	public InitCaseInfoResponseBody initCaseInfo(@Valid InitCaseInfoRequestParameter param) {
		// サービスを呼び出して返す
		InitCaseInfo initCaseInfoResult = initCaseInfoService.initCaseInfo(param);

		return new InitCaseInfoResponseBody(initCaseInfoResult);
	}
}
