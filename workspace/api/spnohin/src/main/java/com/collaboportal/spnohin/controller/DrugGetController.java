package com.collaboportal.spnohin.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.DrugGetService;

//import com.collaboportal.spnohin.entity.DrugGet;
import com.collaboportal.spnohin.model.DrugGetRequestParameter;
import com.collaboportal.spnohin.model.DrugGetResponseBody;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;

//import java.util.List;

@RestController
@RequestMapping("/api")
public class DrugGetController {

	private final DrugGetService service;

	public DrugGetController(@Qualifier("drugGetServiceImpl") DrugGetService service) {
		this.service = service;
	}

	/**
	 * 薬剤・規格容量一覧取得
	 * 
	 * @param param 薬剤・規格容量一覧検索パラメータ
	 * 
	 * @return DrugGetResponseBody<List<DrugGet>>
	 */
	@GetMapping("/drug_specifications_search")
	public DrugGetResponseBody getDrugGets(@Valid DrugGetRequestParameter param) {
		return new DrugGetResponseBody(service.getDrugGets(param));
	}
}