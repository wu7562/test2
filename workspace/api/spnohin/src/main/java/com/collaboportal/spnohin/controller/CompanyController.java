package com.collaboportal.spnohin.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.entity.Company;
import com.collaboportal.spnohin.model.CompanyResponseBody;
import com.collaboportal.spnohin.service.CompanyService;

@RestController
@RequestMapping("/api")
public class CompanyController {

	private final CompanyService companyService;

	public CompanyController(CompanyService companyService) {
		this.companyService = companyService;
	}

	/**
     * 会社一覧取得メソッド
     * 
     * @return レスポンスボディ
     */
	@GetMapping("/companies")
	public CompanyResponseBody<List<Company>> getAllCompanies() {
		return new CompanyResponseBody<List<Company>>(companyService.getAllCompanies());
	}
}
