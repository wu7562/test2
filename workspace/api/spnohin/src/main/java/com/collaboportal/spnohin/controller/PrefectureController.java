package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.PrefectureService;
import com.collaboportal.spnohin.model.PrefectureResponseBody;

import com.collaboportal.spnohin.entity.Prefecture;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PrefectureController {

	private final PrefectureService prefectureService;

	public PrefectureController(PrefectureService prefectureService) {
		this.prefectureService = prefectureService;
	}

	/**
     * 都道府県一覧取得メソッド
     * 
     * @return レスポンスボディ
     */
	@GetMapping("/prefecture")
	public PrefectureResponseBody<List<Prefecture>> getAllPrefecture() {
		return new PrefectureResponseBody<List<Prefecture>>(prefectureService.getPrefecture());
	}
}
