package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;

public interface UpdateCaseInfoService {

	/**
	 * 症例情報更新
	 * 
	 * @param param 症例情報更新パラメータ
	 */
    void updateCaseInfo(CommonUpdateCaseRequestParameter param);
}
