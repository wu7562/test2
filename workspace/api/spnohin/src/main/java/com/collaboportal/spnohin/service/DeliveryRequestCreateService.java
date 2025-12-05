package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DeliveryRequestCreateRequestParameter;

/**
 * createDeliveryRequest サービスIF
 * - 入力チェックと登録処理を司る
 */
public interface DeliveryRequestCreateService {

    /**
     * 納品可否依頼入力を実行する
     * @param body リクエストDTO
     * @return レスポンスDTO（内部コードで成否を表現）
     */
   void createDeliveryRequest(DeliveryRequestCreateRequestParameter body);
}
