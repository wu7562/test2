package com.collaboportal.spnohin.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.GetSexService;
import com.collaboportal.spnohin.model.GetSexResponseBody;

import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api")
public class GetSexController {

	private final GetSexService getSexService;

	public GetSexController(@Qualifier("getSexServiceImpl") GetSexService getSexService) {
		this.getSexService = getSexService;
	}

	/**
	 * 性別一覧取得メソッド
	 * 
	 * @return レスポンスボディ
	 */
	@GetMapping("/sex_search")
	public GetSexResponseBody getAllGetSex() {
		return new GetSexResponseBody(getSexService.getGetSex());
	}
}
