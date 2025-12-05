package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.PatientIdSearch;

import lombok.NoArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
public class PatientIdSearchResponseBody extends BaseResponseBody {

	/** 納品情報 */
	private List<PatientIdSearch> nohin_inf;

	public PatientIdSearchResponseBody(List<PatientIdSearch> nohin_inf) {
		super();
		this.nohin_inf = nohin_inf;
	}

	public PatientIdSearchResponseBody(String nb_err_cod, String err_msg, String err_level) {
		super(nb_err_cod, err_msg, err_level);
		this.nohin_inf = null;
	}
}