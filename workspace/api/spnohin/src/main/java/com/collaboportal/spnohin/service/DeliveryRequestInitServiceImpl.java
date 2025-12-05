package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.DeliveryRequestInit;
import com.collaboportal.spnohin.model.DeliveryRequestInitRequestParameter;
import com.collaboportal.spnohin.repository.DeliveryRequestInitMapper;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.error.InternalErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryRequestInitServiceImpl implements DeliveryRequestInitService {

    private final DeliveryRequestInitMapper deliveryRequestInitMapper;

    @Override
    public DeliveryRequestInit getDeliveryRequestInitData(DeliveryRequestInitRequestParameter params) {
        try {
            return deliveryRequestInitMapper.getDeliveryRequestInit(params)
                    .handleNotFound()
                    .stream()
                    .findFirst().orElse(null);
        } catch (CommonException e) {
            // handleNotFoundはRECORD_NOT_FOUND_ERRORしかスローしないため、if文は不要
            throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR, "対象のデータが見つかりません。", "1");
        }
    }
}