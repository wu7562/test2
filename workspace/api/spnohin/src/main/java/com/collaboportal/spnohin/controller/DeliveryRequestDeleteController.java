package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.DeleteDeliveryRequestParameter;
import com.collaboportal.spnohin.model.DeleteDeliveryResponseBody;
import com.collaboportal.spnohin.service.DeliveryRequestDeleteService;
import com.collaboportal.common.jwt.config.resolver.UserId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 納品可否削除APIのエンドポイントを定義するControllerクラス。
 * 
 * 
 */
@RestController
@RequestMapping("/api")
public class DeliveryRequestDeleteController {

    @Autowired
    private DeliveryRequestDeleteService deleteService;

    /**
     * 納品可否情報を論理削除するAPIエンドポイント。 (POST /api/deliveryRequest_delete)
     */
    @PostMapping("/deliveryRequest_delete")
    public ResponseEntity<DeleteDeliveryResponseBody> deleteDeliveryRequest(
            @RequestBody @Valid DeleteDeliveryRequestParameter request,
            @UserId String userId) {

        deleteService.deleteDeliveryRequest(request, userId);

        DeleteDeliveryResponseBody responseBody = new DeleteDeliveryResponseBody(String.valueOf(HttpStatus.OK.value()), null, null);

        return ResponseEntity.ok(responseBody);
    }
}
