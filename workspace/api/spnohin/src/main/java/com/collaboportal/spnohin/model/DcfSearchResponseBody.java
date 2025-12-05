package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.spnohin.entity.DcfSearch;
import com.collaboportal.common.model.BaseResponseBody;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DcfSearchResponseBody extends BaseResponseBody {

	/** 総件数 */
	private Integer all_su;

	/** 開始行 */
	private Integer sta_row;

	/** 終了行 */
	private Integer end_row;

	/** 処方元医療機関情報 */
	private List<DcfSearch> lst_pre_inf;
}