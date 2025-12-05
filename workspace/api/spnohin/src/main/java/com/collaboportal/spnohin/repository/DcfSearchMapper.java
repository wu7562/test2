package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.DcfSearchResult;
import com.collaboportal.spnohin.model.DcfSearchRequestParameter;

@Mapper
public interface DcfSearchMapper {

	/**
	 * DCF検索
	 * 
	 * @param param DCF検索パラメータ
	 * 
	 * @return DcfSearchResult マッピング用レスポンスボディ
	 */
	DcfSearchResult getDcfSearch(DcfSearchRequestParameter param);
}
