package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.UpdateCaseInfoService;

import org.springframework.web.bind.annotation.RequestBody;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.common.model.BaseResponseBody;

import org.springframework.web.bind.annotation.PostMapping;
import javax.validation.Valid;
import com.collaboportal.common.jwt.config.resolver.UserId;

@RestController
@RequestMapping("/api")
public class UpdateCaseInfoController {

	/** サービス */
	private final UpdateCaseInfoService updateCaseInfoService;

	/** コンストラクタ */
	public UpdateCaseInfoController(UpdateCaseInfoService updateCaseInfoService) {
		this.updateCaseInfoService = updateCaseInfoService;
	}

	/**
	 * 症例情報更新
	 * 
	 * @param param 症例情報更新パラメータ
	 * @return レスポンスボディ
	 */
	@PostMapping("/caseInfo_update")
	public BaseResponseBody updateCaseInfo(@Valid @RequestBody CommonUpdateCaseRequestParameter param, 
										   @UserId String userId) {
		// JWTより取得したユーザIDをパラメータに設定
		param.setUser_id(userId);

		// サービスを呼び出して返す
		updateCaseInfoService.updateCaseInfo(param);
	
		return new BaseResponseBody();
	}
}
