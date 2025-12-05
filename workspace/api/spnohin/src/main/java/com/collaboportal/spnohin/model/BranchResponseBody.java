package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.Branch;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponseBody<T> extends BaseResponseBody {
	
    /** 支店情報 */
	private List<Branch> lst_stn_inf;
	
}
