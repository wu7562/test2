package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.model.BranchRequestParameter;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.Branch;
import com.collaboportal.spnohin.repository.BranchMapper;

@Primary
@Service
public class BranchServiceImpl implements BranchService {

	private final BranchMapper mapper;

	public BranchServiceImpl(BranchMapper mapper) {
		this.mapper = mapper;
	}

	/*
	 * 支店一覧取得
	 * 
	 * @param param 支店一覧検索パラメータ
	 * 
	 * @return List<Branch> 支店情報
	 */
	@Override
	public List<Branch> getBranches(BranchRequestParameter param) {
		List<Branch> branches = mapper.getBranches(param);
		// クエリの取得件数が0件の場合
        if(branches == null || branches.isEmpty()){
            throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
        }
		return branches;
	}
}
