package com.collaboportal.spnohin.controller;

import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.DeliveryRequestInit;
import com.collaboportal.spnohin.model.DeliveryRequestInitRequestParameter;
import com.collaboportal.spnohin.model.DeliveryRequestInitResponse;
import com.collaboportal.spnohin.service.DeliveryRequestInitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Validated
public class DeliveryRequestInitController {

    private final DeliveryRequestInitService deliveryRequestInitService;

    @GetMapping("/deliveryRequest_init")
    public ResponseEntity<DeliveryRequestInitResponse> deliveryRequestInit(
            @Valid DeliveryRequestInitRequestParameter params) {

        try {
            DeliveryRequestInit data = deliveryRequestInitService.getDeliveryRequestInitData(params);
            DeliveryRequestInitResponse responseBody = DeliveryRequestInitResponse.success(data);
            return ResponseEntity.ok(responseBody);

        } catch (CommonException e) {
            DeliveryRequestInitResponse errorResponse = DeliveryRequestInitResponse.error(
                    e.getNbErrCod(),
                    e.getErrMsg(),
                    e.getErrLevel());
            return ResponseEntity.ok(errorResponse);
        }
    }
}