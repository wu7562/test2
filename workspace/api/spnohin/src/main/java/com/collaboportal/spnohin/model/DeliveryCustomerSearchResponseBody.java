package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchResponse;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// 納品先得意先検索APIのレスポンスボディ全体を表すクラス
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryCustomerSearchResponseBody extends BaseResponseBody {
    /**
     * 納品先得意先の検索結果リスト。
     * 検索条件に一致した得意先情報 ({@link DeliveryCustomerSearchResponse}) を格納するリスト
     */
    private CList<DeliveryCustomerSearchResponse> deliveryCustomerList;
    
}