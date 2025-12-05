package com.collaboportal.spnohin.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.entity.Section;
import com.collaboportal.spnohin.model.SectionRequestParameter;
import com.collaboportal.spnohin.model.SectionResponseBody;
import com.collaboportal.spnohin.service.SectionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class SectionController {

	private final SectionService sectionservice;

	public SectionController(SectionService sectionservice) {
		this.sectionservice = sectionservice;
	}

	/**
	 * 課一覧取得
	 * 
	 * @param param 課一覧検索パラメータ
	 * 
	 * @return SectionResponseBody<List<Section>> レスポンスボディ
	 */
	@GetMapping("/sections")
	public SectionResponseBody<List<Section>> getSectiones(@Valid SectionRequestParameter param) {
		return new SectionResponseBody<List<Section>>(sectionservice.getSections(param));
	}
}
