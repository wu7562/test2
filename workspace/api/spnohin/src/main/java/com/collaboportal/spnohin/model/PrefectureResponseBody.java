package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class PrefectureResponseBody<T> extends BaseResponseBody {
	
	/** 都道府県情報 */
	private final T prf_inf;
	
}
