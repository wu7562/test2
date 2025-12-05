package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.SearchShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListRequestParameter;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SearchShoreKanriStatusListMapper {

	/**
	 * 状況一覧検索
	 * 
	 * @param param 状況一覧検索パラメータ
	 * @return　状況一覧検索結果
	 */
	CList<SearchShoreKanriStatusListResult> searchShoreKanriStatusList(
		@Param("param") SearchShoreKanriStatusListRequestParameter param,
		@Param("notChangeable") String notChangeable);
}
