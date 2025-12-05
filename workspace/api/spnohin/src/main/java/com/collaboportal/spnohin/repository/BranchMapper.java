package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.Branch;
import com.collaboportal.spnohin.model.BranchRequestParameter;

@Mapper
public interface BranchMapper {

	/*
	 * 支店一覧検索
	 * 
	 * @param param 支店一覧検索パラメータ
	 * 
	 * @return List<Branch> 支店情報
	 */
	List<Branch> getBranches(BranchRequestParameter param);
	
}
