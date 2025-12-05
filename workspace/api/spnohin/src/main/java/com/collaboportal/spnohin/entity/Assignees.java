package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data; 

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignees implements Serializable {

    /** 担当者ID */
    private String tts_no;

    /** 担当者名 */
    private String tts_nm;
}