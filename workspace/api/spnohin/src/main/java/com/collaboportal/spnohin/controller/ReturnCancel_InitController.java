package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.service.ReturnCancel_InitService;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.collaboportal.spnohin.model.ReturnCancel_InitRequestParameter;
import com.collaboportal.spnohin.model.ReturnCancel_InitResponseBody;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 受注取消・返品 初期表示APIのコントローラークラス
 */
@RestController
@RequestMapping("/api")
public class ReturnCancel_InitController {

	/** サービス */
	private final ReturnCancel_InitService returnCancel_InitService;

	/** コンストラクタ */
	public ReturnCancel_InitController(ReturnCancel_InitService returnCancel_InitService) {
		this.returnCancel_InitService = returnCancel_InitService;
	}

	/**
	 * 受注取消・返品 初期表示
	 *
	 * @param param バリデーションが適用されるリクエストパラメータ
	 * 
	 * @return
	 */
	@GetMapping("/return_cancel_inf_init")
	public ReturnCancel_InitResponseBody getReturnCancel_Init(@Valid ReturnCancel_InitRequestParameter param) {

		// サービスを呼び出す
		CList<ReturnCancel_Init> result = returnCancel_InitService.getReturnCancel_Init(param);

		return new ReturnCancel_InitResponseBody(result);
	}
}