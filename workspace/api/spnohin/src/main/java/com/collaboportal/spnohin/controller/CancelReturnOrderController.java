package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.model.CancelReturnOrderRequestParameter;
import com.collaboportal.spnohin.service.CancelReturnOrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CancelReturnOrderController {

    private final CancelReturnOrderService canselReturnOrderService;

    public CancelReturnOrderController(CancelReturnOrderService canselReturnOrderService) {
        this.canselReturnOrderService = canselReturnOrderService;
    }

    /**
	 * 受注取消・返品メソッド
	 * 
	 * @param param 受注取消・返品パラメータ
	 * 
	 * @return BaseResponseBody レスポンスボディ
	 */
    @PostMapping("/order_cancel_return")
    public BaseResponseBody cancelReturnOrder(@RequestBody @Valid CancelReturnOrderRequestParameter param,
        @UserId String userId) {
        
        /** JWTを利用しユーザIDを取得する */
        param.setUser_id(userId);

        /** サービスを呼び出す */
        canselReturnOrderService.cancelReturnOrder(param);

        return new BaseResponseBody();
    }
}