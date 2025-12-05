package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;

public interface RegisterCaseInfoService {

    /**
	 * 症例情報新規登録
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
    void registerCaseInfo(CommonUpdateCaseRequestParameter param);
}
