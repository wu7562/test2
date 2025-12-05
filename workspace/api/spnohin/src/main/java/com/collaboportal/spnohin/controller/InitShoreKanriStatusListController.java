package com.collaboportal.spnohin.controller;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.common.utils.WebContextUtil;
import com.collaboportal.spnohin.entity.InitShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.InitShoreKanriStatusListRequestParameter;
import com.collaboportal.spnohin.model.InitShoreKanriStatusListResponseBody;
import com.collaboportal.spnohin.service.InitShoreKanriStatusListService;
import com.collaboportal.common.jwt.config.resolver.UserId;

@RestController
@RequestMapping("/api")
public class InitShoreKanriStatusListController {

    // 状況一覧画面初期表示サービス
    private final InitShoreKanriStatusListService initShoreKanriStatusListService;

    // コンストラクタ
    public InitShoreKanriStatusListController(InitShoreKanriStatusListService initShoreKanriStatusListService) {
        this.initShoreKanriStatusListService = initShoreKanriStatusListService;
    }

    /**
     * 状況一覧画面初期表示
     *
     * @param param 状況一覧画面初期表示パラメータ
     * @param userId JWTから取得したユーザID
     * @return レスポンスボディ
     */
    @GetMapping("/shoreKanriStatusList_init")
    public InitShoreKanriStatusListResponseBody initShoreKanriStatusList(
            @Valid InitShoreKanriStatusListRequestParameter param, @UserId String userId) {

        // JWTから役割コード・ロール・ユーザIDを取得する
        String authtoken = WebContextUtil.getCookieValue("AuthToken");
        param.setJob_cod(JwtClaimUtils.get(authtoken, "jobCode", String.class).orElse(null));
        int role = JwtClaimUtils.getRoleAsInt(authtoken).orElse(0);
        param.setUser_id(userId);
        
        // ロールのビット値を利用して「本部ユーザー」かどうかを判定
        param.setHead_quarters_Flag((role & 1) == 1 ? "1" : "0");

        // サービスを呼び出す
        InitShoreKanriStatusListResult initShoreKanriStatusListResult = initShoreKanriStatusListService
                .initShoreKanriStatusList(param);

        // レスポンス返却
        return new InitShoreKanriStatusListResponseBody(initShoreKanriStatusListResult.getLst_ksh_inf(),
                initShoreKanriStatusListResult.getLst_bu_inf(),
                initShoreKanriStatusListResult.getLst_stn_inf(), initShoreKanriStatusListResult.getLst_ka_inf());
    }
}
