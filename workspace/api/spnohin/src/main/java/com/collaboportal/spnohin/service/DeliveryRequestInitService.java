package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.DeliveryRequestInit;
import com.collaboportal.spnohin.model.DeliveryRequestInitRequestParameter;

public interface DeliveryRequestInitService {
    /**
     * 納品可否明細の初期表示データを取得する。
     * 
     * @param params リクエストパラメータ
     * @return 納品可否明細データ
     * @throws DataNotFoundException データが見つからない場合にスローされる
     */
    DeliveryRequestInit getDeliveryRequestInitData(DeliveryRequestInitRequestParameter params);
}