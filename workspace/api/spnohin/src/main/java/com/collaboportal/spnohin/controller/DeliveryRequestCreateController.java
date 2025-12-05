package com.collaboportal.spnohin.controller;

import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.model.DeliveryRequestCreateRequestParameter;
import com.collaboportal.spnohin.service.DeliveryRequestCreateService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeliveryRequestCreateController {

    private final DeliveryRequestCreateService service;

   /**
     * 納品可否依頼の登録（createDeliveryRequest）
     *
     * @param param 登録入力パラメータ
     * @return  処理結果
     */
    @PostMapping( "/deliveryRequest_register")
    public BaseResponseBody createDeliveryRequest(
            @Valid @RequestBody DeliveryRequestCreateRequestParameter param,
            @UserId String userId
    ) {
        // JWT からユーザーIDを設定
        param.setUser_id(userId);

        // サービス層の登録処理を呼び出し
        service.createDeliveryRequest(param);

        // 正常終了
        return new BaseResponseBody();
    }
}