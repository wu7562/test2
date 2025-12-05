package com.collaboportal.spnohin.model;

import com.collaboportal.spnohin.entity.SearchShoreKanriStatusList;
import com.collaboportal.common.model.BaseResponseBody;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SearchShoreKanriStatusListResponseBody extends BaseResponseBody {

    /** 総件数 */
	private Integer all_su;
	
	/** 開始行 */
	private Integer sta_row;

	/** 終了行 */
	private Integer end_row;
	
	/** 状況一覧検索結果 */
	private List<SearchShoreKanriStatusList> status_list;
}