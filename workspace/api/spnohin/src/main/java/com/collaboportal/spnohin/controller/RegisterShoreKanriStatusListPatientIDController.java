package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.RegisterShoreKanriStatusListPatientIDService;

import org.springframework.web.bind.annotation.RequestBody;

import com.collaboportal.spnohin.model.RegisterShoreKanriStatusListPatientIDRequestParameter;
import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.common.model.BaseResponseBody;

import org.springframework.web.bind.annotation.PostMapping;

import javax.validation.Valid;

@RestController
@RequestMapping("/api")
public class RegisterShoreKanriStatusListPatientIDController {

	/** 患者ID登録サービス */
	private final RegisterShoreKanriStatusListPatientIDService service;

	/** コンストラクタ */
	public RegisterShoreKanriStatusListPatientIDController(
			RegisterShoreKanriStatusListPatientIDService service) {
		this.service = service;
	}

	/**
	 * 患者ID登録
	 * 
	 * @param param  患者ID登録パラメータ
	 * @param userId JWTから取得したユーザID
	 * @return レスポンスボディ
	 */
	@PostMapping("/shoreKanriStatusList_patientID_register")
	public BaseResponseBody registerShoreKanriStatusListPatientID(
			@Valid @RequestBody RegisterShoreKanriStatusListPatientIDRequestParameter param,
			@UserId String userId) {
		// JWTより取得したユーザIDをパラメータに設定
		param.setUser_id(userId);

		// サービスを呼び出す
		service.registerShoreKanriStatusListPatientID(param);

		return new BaseResponseBody();
	}
}
