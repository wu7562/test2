package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.GetSex;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GetSexResponseBody extends BaseResponseBody {

	/** 性別情報 */
	private List<GetSex> lst_sex_inf;
}
