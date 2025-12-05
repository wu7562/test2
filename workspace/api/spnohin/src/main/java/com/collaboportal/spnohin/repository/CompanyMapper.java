package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.Company;

@Mapper
public interface CompanyMapper {

	/**
      * 会社一覧取得メソッド
      * 
      * @return 会社一覧のリスト
      */
	List<Company> getAllCompanies();
	
}
