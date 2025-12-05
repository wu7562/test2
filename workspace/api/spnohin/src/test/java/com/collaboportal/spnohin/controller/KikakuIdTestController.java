package com.collaboportal.spnohin.controller;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.common.jwt.config.resolver.KikakuIDs;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * {@link KikakuID} および {@link KikakuIDs} アノテーションの動作をテストするためのコントローラー。
 * これらのアノテーションが付与された引数に、JWTトークンから抽出した企画IDが正しく注入されることを確認します。
 */
@RestController
public class KikakuIdTestController {

    /**
     * 単一の企画IDを取得するテストエンドポイント。
     * <p>
     * {@link KikakuID}アノテーションによって、JWTトークン内の企画IDが{@code kikakuId}に設定されることを検証します。
     *
     * @param kikakuId {@link KikakuID}アノテーションによりJWTトークンから注入された企画ID
     * @return 注入された企画ID
     */
    @GetMapping("/api/test/kikakuId")
    public String getKikakuId(@KikakuID String kikakuId) {
        return kikakuId;
    }

    /**
     * 複数の企画IDを取得するテストエンドポイント。
     * <p>
     * {@link KikakuIDs}アノテーションによって、JWTトークン内の企画IDリストが{@code kikakuIds}に設定されることを検証します。
     *
     * @param kikakuIds {@link KikakuIDs}アノテーションによりJWTトークンから注入された企画IDのリスト
     * @return 注入された企画IDをカンマ区切りで連結した文字列
     */
    @GetMapping("/api/test/kikakuIds")
    public String getKikakuIds(@KikakuIDs List<String> kikakuIds) {
        return String.join(",", kikakuIds);
    }
}