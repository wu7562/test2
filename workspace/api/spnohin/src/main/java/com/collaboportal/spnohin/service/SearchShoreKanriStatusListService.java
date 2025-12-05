package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.SearchShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListRequestParameter;

public interface SearchShoreKanriStatusListService {

    /**
	 * 状況一覧検索
	 * 
	 * @param param 状況一覧検索パラメータ
	 * @return 状況一覧検索結果
	 */
    SearchShoreKanriStatusListResult searchShoreKanriStatusList(SearchShoreKanriStatusListRequestParameter param);
}
