package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data; 

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Branch implements Serializable {

    /** 支店No. */
    private String stn_no;

    /** 支店名 */
    private String stn_nm;
}