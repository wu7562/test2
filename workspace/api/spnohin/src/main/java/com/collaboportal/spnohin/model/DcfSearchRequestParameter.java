package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.BaseRequestParameter;
import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class DcfSearchRequestParameter extends BaseRequestParameter {

	/** 処方元医療機関名（元入力値） */
	private final String pre_nm;

	/** 処方元医療機関名（半角カナ変換後） */
	private final String conv_pre_nm;

	/** 都道府県コード */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String pre_prf_cod;

	/** 住所 */
	private final String pre_adr;

	/** 電話番号 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String pre_tel_no;

	/** コンストラクタ */
	public DcfSearchRequestParameter(String pre_nm, String conv_pre_nm, String pre_prf_cod, String pre_adr,
			String pre_tel_no,
			Integer limit, Integer offset) {
		this.pre_nm = pre_nm;
		this.conv_pre_nm = conv_pre_nm;
		this.pre_prf_cod = pre_prf_cod;
		this.pre_adr = pre_adr;
		this.pre_tel_no = pre_tel_no;
		this.limit = limit;
		this.offset = offset;
	}
}