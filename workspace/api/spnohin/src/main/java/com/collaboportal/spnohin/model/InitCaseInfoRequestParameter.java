package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class InitCaseInfoRequestParameter {

	/** 納品可否判断情報内部ID */
	@NotNull
	@NotBlank
	private String nohinkahi_joho_id;
}