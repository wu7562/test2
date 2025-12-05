package com.collaboportal.spnohin.repository;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.DeliveryRequestInit;
import com.collaboportal.spnohin.model.DeliveryRequestInitRequestParameter;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeliveryRequestInitMapper {

    /**
     * 納品可否明細画面の初期表示データを取得する。
     * 
     *
     * @param params 納品可否判断情報内部IDを含むパラメータオブジェクト
     * @return 納品可否明細データ
     */
    CList<DeliveryRequestInit> getDeliveryRequestInit(DeliveryRequestInitRequestParameter params);

}