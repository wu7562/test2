package com.collaboportal.spnohin.service;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.collaboportal.spnohin.model.ReturnCancel_InitRequestParameter;

public interface ReturnCancel_InitService {

    /**
     * 受注取消・返品を初期表示
     * 
     */
    CList<ReturnCancel_Init> getReturnCancel_Init(ReturnCancel_InitRequestParameter param);
}
