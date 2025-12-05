package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
//import com.collaboportal.spnohin.entity.PatientIdSearch_change;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientIdSearch_changeResponseBody extends BaseResponseBody {

	/** 納品回数ステータス */
	private String status;

	/** 患者ID */
	private String kanja_id;

}