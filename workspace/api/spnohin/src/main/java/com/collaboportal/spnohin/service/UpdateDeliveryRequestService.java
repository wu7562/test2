package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.UpdateDeliveryRequestRequestParameter;

/**
 * updateDeliveryRequest サービスIF
 */
public interface UpdateDeliveryRequestService {

    /**
     * 納品可否依頼の更新を実行する
     *
     * @param body   リクエストDTO
     * @return レスポンスDTO
     */
    void updateDeliveryRequest(UpdateDeliveryRequestRequestParameter body);

}
