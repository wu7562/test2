package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DeliveryRequestListRequestParameter;
import com.collaboportal.spnohin.model.DeliveryRequestListResponseBody;

/**
 * 納品可否依頼一覧 サービスインタフェース.
 *
 */
public interface DeliveryRequestListService {

    /**
     * 納品可否依頼一覧を検索します.
     *
     * @param param 検索条件（ページング/各種フィルタ）
     * @return レスポンス（BaseResponseBodyヘッダ＋明細リスト）
     */
    DeliveryRequestListResponseBody getDeliveryRequestList(DeliveryRequestListRequestParameter param);
}
