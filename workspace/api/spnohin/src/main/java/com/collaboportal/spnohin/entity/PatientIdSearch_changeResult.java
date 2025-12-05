package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;
//import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class PatientIdSearch_changeResult implements Serializable {

    /** 患者ID */
    private String kanja_id;

    /** 納品回数ステータス */
    private String status;

}