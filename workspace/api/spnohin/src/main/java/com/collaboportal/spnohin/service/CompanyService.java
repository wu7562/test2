package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.Company;

public interface CompanyService {

	/**
     * 会社一覧取得メソッド
     * 
     * @return 会社一覧のリスト
     */
	List<Company> getAllCompanies();
}
