package com.collaboportal.spnohin.controller;

import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.spnohin.model.DecideDeliveryRequestParameter;
import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.service.DecideDeliveryRequestService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DecideDeliveryRequestController {

    private final DecideDeliveryRequestService service;

  /**
  * 納品可否判断決定メソッド（納品可／差し戻し）
  *
  * @param body 納品可否判断入力パラメータ
  * @return DecideDeliveryRequestResponseBody レスポンスボディ
  */
  @PostMapping("/deliveryRequest_decision")
    public BaseResponseBody decideDeliveryRequest(
            @Valid @RequestBody DecideDeliveryRequestParameter body,
            @UserId String userId) {

        /** JWTを利用し企画IDとユーザIDを設定する */
        body.setUser_id(userId);

        /** サービス呼び出し */
        service.decideDeliveryRequest(body);

        return new BaseResponseBody();
    }
}