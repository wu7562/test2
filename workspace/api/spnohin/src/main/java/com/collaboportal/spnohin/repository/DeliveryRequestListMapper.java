package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.DeliveryRequestListSearchResult;
import com.collaboportal.spnohin.model.DeliveryRequestListRequestParameter;

/**
 * 納品可否依頼一覧 Mapperインタフェース
 */
@Mapper
public interface DeliveryRequestListMapper {

    /**
     * 納品可否依頼一覧を検索します.
     * @param param 検索条件
     * @return 検索結果リスト
     */
     CList<DeliveryRequestListSearchResult> getDeliveryRequestList(DeliveryRequestListRequestParameter param);
}
