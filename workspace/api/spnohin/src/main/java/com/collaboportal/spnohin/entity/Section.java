package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import lombok.Data; 

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Section implements Serializable {

    /** 課No. */
    private String ka_cod;

    /** 課名 */
    private String ka_nm;
}