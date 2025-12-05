package com.collaboportal.spnohin.controller;

import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.spnohin.model.UpdateDeliveryRequestRequestParameter;
import com.collaboportal.spnohin.service.UpdateDeliveryRequestService;
import com.collaboportal.common.model.BaseResponseBody;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UpdateDeliveryRequestController {

private final UpdateDeliveryRequestService service;

/**
 * 納品可否依頼の修正（updateDeliveryRequest）
 *
 * @param param 更新入力パラメータ
 * @return 処理結果（BaseResponseBody）
 */
    @PostMapping("/deliveryRequest_update")
    public BaseResponseBody updateDeliveryRequest(
            @Valid @RequestBody UpdateDeliveryRequestRequestParameter param,
            @UserId String userId
    ) {
        // JWT からユーザーIDを設定
        param.setUser_id(userId);

        // サービス層の更新処理を呼び出し
        service.updateDeliveryRequest(param);

        // 正常終了
        return new BaseResponseBody();
    }
}
