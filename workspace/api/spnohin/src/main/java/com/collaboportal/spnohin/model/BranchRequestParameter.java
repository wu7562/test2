package com.collaboportal.spnohin.model;

import lombok.Getter;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
public class BranchRequestParameter {

	/** コンストラクタ */
	public BranchRequestParameter(String ksh_no, String bu_no) {
		this.ksh_no = ksh_no;
		this.bu_no = bu_no;
	}

	/** 会社No. */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String ksh_no;

	/** 部No. */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String bu_no;

}
