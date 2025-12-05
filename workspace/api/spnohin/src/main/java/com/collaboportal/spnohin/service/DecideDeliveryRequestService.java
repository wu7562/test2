package com.collaboportal.spnohin.service;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.model.DecideDeliveryRequestParameter;

public interface DecideDeliveryRequestService {

    /**
     * 納品可否判断情報の登録処理
     *
     * @param param リクエストDTO（内部情報ID、判定結果、連絡内容など）
     * @return 処理結果
     */
    BaseResponseBody decideDeliveryRequest(DecideDeliveryRequestParameter param);
}
