package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.DrugGet;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class DrugGetResponseBody extends BaseResponseBody {

	/** 薬剤情報 */
	private List<DrugGet> lst_yaku_inf;
}
