package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientIDResult implements Serializable {

    /** 総件数 */
    private Integer all_su;

    /** 患者ID情報一覧 */
    private List<PatientID> knj_inf ;

}
