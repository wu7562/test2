package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SalesDepartmentResponseBody<T> extends BaseResponseBody {
	
    // 営業部情報
	private final T lst_bu_inf;
	
}
