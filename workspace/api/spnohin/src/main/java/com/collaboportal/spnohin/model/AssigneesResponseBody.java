package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.Assignees;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AssigneesResponseBody<T> extends BaseResponseBody {
	
    /** 担当者情報 */
	private List<Assignees> lst_tts_inf;
	
}
