package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
@Setter
public class CommonUpdateCaseRequestParameter {

	/** 納品可否判断情報内部ID */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
	private String nohinkahi_joho_id;

	/** 患者ID */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
	private String knjjh_id;

	/** 企画ID */
	@NotNull
	@NotBlank
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
	private String kkk_id;

	/** 投与日 */
	private String toyo_ymd;

	/** 投与日不明フラグ */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String toyo_ymd_flg;

	/** 処方日 */
	private String shoho_ymd;

	/** 処方日不明フラグ */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String shoho_ymd_flg;

	/** 投与(処方)回数 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String toyo_cnt;

	/** 投与(処方)回数不明フラグ */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String toyo_cnt_flg;

	/** 投与(処方)量 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String toyo_amt;

	/** 処方日数 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String shoho_days;

	/** 次回投与(処方)予定日 */
	private String next_toyo_ymd;

	/** 次回投与(処方)予定日不明フラグ */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private String next_toyo_ymd_flg;

	/** MRへの連絡 */
	private String mr_rnrk_zku;

	/** 備考1 */
	private String biko_1;

	/** 備考2 */
	private String biko_2;

	/** 備考3 */
	private String biko_3;

	/** 備考4 */
	private String biko_4;

	/** 備考5 */
	private String biko_5;

	/** 不明区分 */
	private int fumei_kbn;

	/** ユーザID */
	private String user_id;
}