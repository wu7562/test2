package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Company implements Serializable {

    /** 会社No. */    
    private String ksh_no;

    /** 会社名 */
    private String ksh_nm;
}