package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DeleteDeliveryRequestParameter;

/**
 * 納品可否削除機能のビジネスロジックを定義するインターフェース。
 * 
 * 
 */
public interface DeliveryRequestDeleteService {

    /**
     * 納品可否情報を論理削除する。
     * 
     * @param request APIリクエストから受け取ったデータ
     * @param userId  操作を実行しているユーザーのID
     */
    void deleteDeliveryRequest(DeleteDeliveryRequestParameter request, String userId);
}