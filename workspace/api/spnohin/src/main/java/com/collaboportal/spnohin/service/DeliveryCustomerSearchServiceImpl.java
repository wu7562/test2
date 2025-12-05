package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;


import com.collaboportal.spnohin.entity.DeliveryCustomerSearchRequest;
import com.collaboportal.spnohin.entity.DeliveryCustomerSearchResponse;
import com.collaboportal.spnohin.repository.DeliveryCustomerSearchMapper;

@Primary
@Service
public class DeliveryCustomerSearchServiceImpl implements DeliveryCustomerSearchService {

    private final DeliveryCustomerSearchMapper mapper;

    public DeliveryCustomerSearchServiceImpl(DeliveryCustomerSearchMapper mapper){
        this.mapper = mapper;
    }

    /*
     * 納品先得意先取得
     *
     * @param param 納品先得意先検索パラメータ
     *
     * @return CList<DeliveryCustomerSearchResponse> 納品先得意先情報
     */
   @Override
    public List<DeliveryCustomerSearchResponse> getDeliveryCustomer(DeliveryCustomerSearchRequest param) {
    return mapper.getDeliveryCustomer(param).handleNotFound(); 
    }
}