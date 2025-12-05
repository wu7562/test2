package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.InitCaseInfo;
import com.collaboportal.spnohin.model.InitCaseInfoRequestParameter;

public interface InitCaseInfoService {

    /**
	 * 症例情報詳細表示
	 * 
	 * @param param 症例情報詳細表示パラメータ
	 * @return 症例情報詳細表示エンティティ
	 */
    InitCaseInfo initCaseInfo(InitCaseInfoRequestParameter param);
}
