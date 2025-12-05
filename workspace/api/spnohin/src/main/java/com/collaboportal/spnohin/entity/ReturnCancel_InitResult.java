package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class ReturnCancel_InitResult implements Serializable {

    /** 受注取消返品情報 */
    private List<ReturnCancel_Init> del_re_inf;
}