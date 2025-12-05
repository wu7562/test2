package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.CancelReturnOrderRequestParameter;

public interface CancelReturnOrderService {

    /**
	 * 受注取消・返品メソッド
	 * 
	 * @param param 受注取消・返品パラメータ
	 */
    void cancelReturnOrder(CancelReturnOrderRequestParameter param);
}
