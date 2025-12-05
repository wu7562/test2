package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class SalesDepartmentRequestParameter {

	public SalesDepartmentRequestParameter(String ksh_no) {
		this.ksh_no = ksh_no;
	}

    // 会社No
	@NotNull
	@NotBlank
    @Pattern(regexp=Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String ksh_no;

}
