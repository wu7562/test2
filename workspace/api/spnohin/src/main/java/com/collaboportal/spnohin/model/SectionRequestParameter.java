package com.collaboportal.spnohin.model;

import lombok.Getter;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
public class SectionRequestParameter {

	/** コンストラクタ */
	public SectionRequestParameter(String ksh_cod, String bu_cod, String stn_cod) {
		this.ksh_cod = ksh_cod;
		this.bu_cod = bu_cod;
		this.stn_cod = stn_cod;
	}

	/** 会社No. */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String ksh_cod;

	/** 部No. */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String bu_cod;

	/** 支店No. */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String stn_cod;

}
