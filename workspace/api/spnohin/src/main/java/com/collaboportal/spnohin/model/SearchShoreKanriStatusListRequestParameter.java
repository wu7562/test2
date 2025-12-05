package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

import com.collaboportal.common.utils.BaseRequestParameter;
import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.Pattern;

@Getter
@Setter
public class SearchShoreKanriStatusListRequestParameter extends BaseRequestParameter {

	/** 会社No. */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String ksh_cod;

    /** 営業部No. */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String egb_cod;

    /** 支店No. */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String stn_cod;

    /** 課No. */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String ka_cod;

	/** 状態(患者ID) */
	private Integer sts_knjjh_id;

	/** 状態(症例入力) */
	private Integer sts_shore_nyuryoku;

	/** 企画ID */
    private String kkk_id;

    /** 患者ID */
    private String knjjh_id;

	/** 売上日 開始日 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String urg_ymd_stt;

    /** 売上日 終了日 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String urg_ymd_end;

	/** 本部フラグ */
    private int head_quarters_Flag;
}