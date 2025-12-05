package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectName implements Serializable {
    
    /** 企画ID */
    private String kkk_no;

    /** 企画名 */
    private String kkk_nm;
}