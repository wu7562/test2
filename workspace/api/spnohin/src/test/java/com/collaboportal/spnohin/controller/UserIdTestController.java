package com.collaboportal.spnohin.controller;

import com.collaboportal.common.jwt.config.resolver.UserId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@link UserId} アノテーションの動作をテストするためのコントローラー。
 * このアノテーションが付与された引数に、JWTトークンから抽出したユーザーIDが正しく注入されることを確認します。
 */
@RestController
public class UserIdTestController {

    /**
     * ユーザーIDを取得するテストエンドポイント。
     * <p>
     * {@link UserId}アノテーションによって、JWTトークン内のユーザーIDが{@code userId}に設定されることを検証します。
     *
     * @param userId {@link UserId}アノテーションによりJWTトークンから注入されたユーザーID
     * @return 注入されたユーザーID
     */
    @GetMapping("/api/test/userId")
    public String getUserId(@UserId String userId) {
        return userId;
    }
}