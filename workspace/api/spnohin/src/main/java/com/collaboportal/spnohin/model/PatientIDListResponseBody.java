package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.PatientID;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientIDListResponseBody extends BaseResponseBody {

    /** 総件数 */
    private Integer all_su;

    /** 開始行 */
    private Integer sta_row;

    /** 終了行 */
    private Integer end_row;

    /** 患者ID情報（リスト） */
	private List<PatientID> knj_inf;
}
