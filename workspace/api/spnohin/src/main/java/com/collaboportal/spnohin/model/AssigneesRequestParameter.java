package com.collaboportal.spnohin.model;

import lombok.Getter;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
public class AssigneesRequestParameter {

	/** コンストラクタ */
    public AssigneesRequestParameter(String ksh_cod, String bu_cod, String stn_cod, String ka_cod) {
        this.ksh_cod = ksh_cod;
		this.bu_cod = bu_cod;
		this.stn_cod = stn_cod;
        this.ka_cod = ka_cod;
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
    
	/** 課No.(外部) */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String ka_cod;
}
