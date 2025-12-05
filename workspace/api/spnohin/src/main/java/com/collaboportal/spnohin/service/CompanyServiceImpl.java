package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.Company;
import com.collaboportal.spnohin.repository.CompanyMapper;

@Primary
@Service
public class CompanyServiceImpl implements CompanyService {

	private final CompanyMapper companyMapper;

	public CompanyServiceImpl(CompanyMapper companyMapper) {
		this.companyMapper = companyMapper;
	}

	/**
     * 会社一覧取得メソッド
     * 
     * @return 会社一覧のリスト
     */
	@Override
	public List<Company> getAllCompanies() {
		List<Company> allCompanies = companyMapper.getAllCompanies();
		// クエリの取得件数が0件の場合
		if(allCompanies == null || allCompanies.size() == 0) {
			throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		}

		return allCompanies;
	}
}
