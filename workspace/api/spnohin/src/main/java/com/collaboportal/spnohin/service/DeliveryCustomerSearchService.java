package com.collaboportal.spnohin.service;
import java.util.List;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchRequest;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchResponse;

// 納品先得意先の検索に関するビジネスロジックを定義するServiceインターフェース

public interface DeliveryCustomerSearchService {
   
//    条件に基いて納品先得意先情報を取得
//  @param param 検索条件 (得意先コードなど) を格納したリクエストオブジェクト
//  @return 検索結果の得意先情報リスト
    List<DeliveryCustomerSearchResponse> getDeliveryCustomer(DeliveryCustomerSearchRequest param);
}