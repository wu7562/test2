package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.DcfSearchResult;
import com.collaboportal.spnohin.model.DcfSearchRequestParameter;

public interface DcfSearchService {

	/**
	 * DCF検索
	 * 
	 * @param param DCF検索パラメータ
	 * 
	 * @return DcfSearchResult マッピング用レスポンスボディ
	 */
	DcfSearchResult getDcfSearchList(DcfSearchRequestParameter param);
}
