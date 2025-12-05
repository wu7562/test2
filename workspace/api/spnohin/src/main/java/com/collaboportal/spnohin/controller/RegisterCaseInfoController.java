package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.RegisterCaseInfoService;

import org.springframework.web.bind.annotation.RequestBody;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.common.model.BaseResponseBody;

import org.springframework.web.bind.annotation.PostMapping;
import javax.validation.Valid;

@RestController
@RequestMapping("/api")
public class RegisterCaseInfoController {

	/** 症例情報新規登録サービス */
	private final RegisterCaseInfoService registerCaseInfoService;

	/** コンストラクタ */
	public RegisterCaseInfoController(RegisterCaseInfoService registerCaseInfoService) {
		this.registerCaseInfoService = registerCaseInfoService;
	}

	/**
	 * 症例情報新規登録
	 * 
	 * @param param 症例情報新規登録パラメータ
	 * @return レスポンスボディ
	 */
	@PostMapping("/caseInfo_register")
	public BaseResponseBody registerCaseInfo(@Valid @RequestBody CommonUpdateCaseRequestParameter param, 
											 @UserId String userId) {
		// JWTより取得したユーザIDをパラメータに設定
		param.setUser_id(userId);

		// サービスを呼び出す
		registerCaseInfoService.registerCaseInfo(param);

		return new BaseResponseBody();
	}
}
