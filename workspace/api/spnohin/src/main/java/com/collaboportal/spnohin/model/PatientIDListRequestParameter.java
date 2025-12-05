package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.BaseRequestParameter;
import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
public class PatientIDListRequestParameter extends BaseRequestParameter {
    
	/** コンストラクタ */
	public PatientIDListRequestParameter(String kkk_id, String knjjh_id, String knjjh_dlt_fg, String trk_ymd_stt, String trk_ymd_end, Integer limit, Integer offset) {
		this.kkk_id = kkk_id;
		this.knjjh_id = knjjh_id;
		this.knjjh_dlt_fg = knjjh_dlt_fg;
		this.trk_ymd_stt = trk_ymd_stt;
        this.trk_ymd_end = trk_ymd_end;
		this.limit = limit;
		this.offset = offset;
	}

	/** 企画ID (JWT) */
	@Setter
	private String kkk_id;

	/** 患者ID */
	private final String knjjh_id;

	/** 削除状態 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String knjjh_dlt_fg;

	/** 登録開始日 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String trk_ymd_stt;

	/** 登録終了日 */
	@Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
	private final String trk_ymd_end;


}
