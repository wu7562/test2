package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchRequest;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchResponse;


// 納品先得意先情報の検索を行うMyBatis Mapperインターフェース

@Mapper
public interface DeliveryCustomerSearchMapper {

// 指定された条件で納品先得意先を検索
// @return 検索結果の得意先情報リスト
CList<DeliveryCustomerSearchResponse> getDeliveryCustomer(DeliveryCustomerSearchRequest param);
}
