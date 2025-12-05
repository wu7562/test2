package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.PatientConnectionCandidatesInit;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientConnectionCandidatesInitResponseBody extends BaseResponseBody {

    /** 納品先情報 */
    private List<PatientConnectionCandidatesInit> nohin_inf;
}
