package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CompanyResponseBody<T> extends BaseResponseBody {
	
	/** 会社名情報 */
	private final T lst_ksh_inf;
	
}
