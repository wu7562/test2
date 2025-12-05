package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;

import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.spnohin.entity.SearchShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListRequestParameter;
import com.collaboportal.spnohin.repository.SearchShoreKanriStatusListMapper;

import java.util.List;

@Service
public class SearchShoreKanriStatusListServiceImpl implements SearchShoreKanriStatusListService {

	/** 状況一覧検索マッパー */
	private final SearchShoreKanriStatusListMapper mapper;

	/** コンストラクタ */
	public SearchShoreKanriStatusListServiceImpl(SearchShoreKanriStatusListMapper mapper) {
		this.mapper = mapper;
	}

	/**
	 * 状況一覧検索
	 * 
	 * @param param 状況一覧検索パラメータ
	 * @return 状況一覧検索結果
	 */
	@Override
	public SearchShoreKanriStatusListResult searchShoreKanriStatusList(SearchShoreKanriStatusListRequestParameter param) {

		// JWTからユーザの所属情報を取得
		String notChangeable = JwtClaimUtils.getDepartCodes();

		// 状況一覧検索クエリを呼び出す
        List<SearchShoreKanriStatusListResult> result = mapper.searchShoreKanriStatusList(param, notChangeable).handleNotFound();

		// CListから最初の要素を取得して返す
        return result.get(0);
	}
}
