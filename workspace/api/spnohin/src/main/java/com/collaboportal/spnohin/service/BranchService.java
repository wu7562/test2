package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.Branch;
import com.collaboportal.spnohin.model.BranchRequestParameter;

public interface BranchService {

    /*
	 * 支店一覧検索
	 * 
	 * @param param 支店一覧検索パラメータ
	 * 
	 * @return List<Branch> 支店情報
	 */
    List<Branch> getBranches(BranchRequestParameter param);
    
}
