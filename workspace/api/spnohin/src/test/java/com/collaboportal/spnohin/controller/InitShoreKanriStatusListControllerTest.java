package com.collaboportal.spnohin.controller;

import com.collaboportal.common.ConfigManager;
import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql(scripts = "/sql/InitShoreKanriStatusListControllerTest.sql",
     executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.aop.proxy-target-class=false",
    "spring.main.allow-bean-definition-overriding=true",
    "spring.jackson.serialization.write-dates-as-timestamps=false",
    // 本部権限用プロパティ（全フラグ=1）
    "util.collaboportal.positioncode.headquarters=1,1,1,1|1,1,1,1",  
    // 職種コード02用プロパティ（特定のフラグパターン）
    "util.collaboportal.positioncode.02=0,1,0,1|0,1,0,1", 
    // 職種コード99用プロパティ（別のフラグパターン）
    "util.collaboportal.positioncode.99=1,0,1,0|1,0,1,0",
    // その他職種コード用プロパティ（全フラグ=0）
    "util.collaboportal.positioncode.other=0,0,0,0|0,0,0,0"
})
class InitShoreKanriStatusListControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String hqToken;      // 非本部ユーザートークン
    private String nonHqToken;   // 非本部ユーザートークン
    private String hqTokenWithRoleOne; // 本部ユーザー
    private String nonExistentUserToken; // 存在しないユーザーのトークン

    /**
     * <b>JWTトークン生成メソッド</b>
     * <p>テスト用の認証トークンを生成する。</p>
     * @param claims トークンに含めるクレーム情報
     * @return 生成されたJWTトークン文字列
     */
    private String generateToken(Map<String, Object> claims) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + 3600 * 1000); // 1時間後

        var builder = Jwts.builder()
                .setIssuedAt(now)
                .setExpiration(exp);

        if (claims != null) {
            claims.forEach(builder::claim);
        }

        return builder
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(ConfigManager.getConfig().getSecretKey())))
                .compact();
    }

    /**
     * <b>テスト前セットアップ</b>
     * <p>各テストメソッド実行前に、各種テストユーザーのトークンを生成する。</p>
     */
    @BeforeEach
    void setUp() {
        // 非本部ユーザー
        Map<String, Object> hqClaims = new HashMap<>();
        hqClaims.put("jobCode", "01");
        hqClaims.put("userId", "001");
        hqClaims.put("role", 0);
        // 注意: headquartersFlagはロールビット計算に基づきコントローラーで設定される
        hqToken = generateToken(hqClaims);

        // 非本部ユーザー
        Map<String, Object> nonHqClaims = new HashMap<>();
        nonHqClaims.put("jobCode", "02");
        nonHqClaims.put("userId", "002");
        nonHqClaims.put("role", 0);
        // 注意: headquartersFlagはロールビット計算に基づきコントローラーで設定される
        nonHqToken = generateToken(nonHqClaims);

        // 本部ユーザー role=1 (headquartersFlag = "1")
        Map<String, Object> hqClaimsWithRoleOne = new HashMap<>();
        hqClaimsWithRoleOne.put("jobCode", "01");
        hqClaimsWithRoleOne.put("userId", "001");
        hqClaimsWithRoleOne.put("role", 1);
        hqTokenWithRoleOne = generateToken(hqClaimsWithRoleOne);

        // 存在しないユーザー
        Map<String, Object> nonExistentUserClaims = new HashMap<>();
        nonExistentUserClaims.put("jobCode", "99");
        nonExistentUserClaims.put("userId", "999");
        nonExistentUserClaims.put("role", 0);
        nonExistentUserToken = generateToken(nonExistentUserClaims);
    }

    /**
     * <b>認証クッキー生成メソッド</b>
     * <p>テストリクエスト用の認証クッキーを生成する。</p>
     * @param token JWTトークン文字列
     * @return 認証クッキーオブジェクト
     */
    private Cookie authCookie(String token) {
        return new Cookie("AuthToken", token);
    }

    @Nested
    @DisplayName("正常系テスト")
    class SuccessTests {

        /**
         * <b>正常系: 非本部ユーザ且つjobcodeで制御情報を取得できない場合、その他の制御情報を取得し、正常処理されることを確認。</b>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("非本部ユーザ positioncode.other")
        void success_hqUser() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init")
                            .cookie(authCookie(hqToken)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("200")))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))

                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_cod", is("KSH001")))
                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_nm", is("本社１")))
                    .andExpect(jsonPath("$.lst_ksh_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_ksh_inf.def_flg", is("0")))

                    .andExpect(jsonPath("$.lst_bu_inf.bu_cod", is("BU001")))
                    .andExpect(jsonPath("$.lst_bu_inf.bu_nm", is("営業部１")))
                    .andExpect(jsonPath("$.lst_bu_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_bu_inf.def_flg", is("0")))

                    .andExpect(jsonPath("$.lst_stn_inf.stn_cod", is("STN001")))
                    .andExpect(jsonPath("$.lst_stn_inf.stn_nm", is("東京支店１")))
                    .andExpect(jsonPath("$.lst_stn_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_stn_inf.def_flg", is("0")))

                    .andExpect(jsonPath("$.lst_ka_inf.ka_cod", is("KA001")))
                    .andExpect(jsonPath("$.lst_ka_inf.ka_nm", is("第一課")))
                    .andExpect(jsonPath("$.lst_ka_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_ka_inf.def_flg", is("0")));
        }

        /**
         * <b>正常系: 非本部ユーザ且つjobcodeで制御情報を取得できた場合、正常終了されることを確認。</b>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("非本部ユーザ positioncode.02")
        void success_nonHqUser_noData() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init")
                            .cookie(authCookie(nonHqToken)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("200")))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))

                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_cod", is("KSH002")))
                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_nm", is("本社２")))
                    .andExpect(jsonPath("$.lst_ksh_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_ksh_inf.def_flg", is("0")))

                    .andExpect(jsonPath("$.lst_bu_inf.bu_cod", is("BU002")))
                    .andExpect(jsonPath("$.lst_bu_inf.bu_nm", is("営業部２")))
                    .andExpect(jsonPath("$.lst_bu_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_bu_inf.def_flg", is("1")))

                    .andExpect(jsonPath("$.lst_stn_inf.stn_cod", is("STN002")))
                    .andExpect(jsonPath("$.lst_stn_inf.stn_nm", is("東京支店２")))
                    .andExpect(jsonPath("$.lst_stn_inf.hnk_flg", is("0")))
                    .andExpect(jsonPath("$.lst_stn_inf.def_flg", is("0")))

                    .andExpect(jsonPath("$.lst_ka_inf.ka_cod", is("KA002")))
                    .andExpect(jsonPath("$.lst_ka_inf.ka_nm", is("第二課")))
                    .andExpect(jsonPath("$.lst_ka_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_ka_inf.def_flg", is("1")));
        }

        /**
         * <b>正常系: 本部ユーザの場合、本部用の制御情報を取得し、その他の情報は設定されず、正常終了することを確認。</b>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("本部ユーザー positioncode.headquarters")
        void success_hqUser_role_one() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init")
                            .cookie(authCookie(hqTokenWithRoleOne)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("200")))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))

                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_cod", nullValue()))
                    .andExpect(jsonPath("$.lst_ksh_inf.ksh_nm", nullValue()))
                    .andExpect(jsonPath("$.lst_ksh_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_ksh_inf.def_flg", is("1")))

                    .andExpect(jsonPath("$.lst_bu_inf.bu_cod", nullValue()))
                    .andExpect(jsonPath("$.lst_bu_inf.bu_nm", nullValue()))
                    .andExpect(jsonPath("$.lst_bu_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_bu_inf.def_flg", is("1")))

                    .andExpect(jsonPath("$.lst_stn_inf.stn_cod", nullValue()))
                    .andExpect(jsonPath("$.lst_stn_inf.stn_nm", nullValue()))
                    .andExpect(jsonPath("$.lst_stn_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_stn_inf.def_flg", is("1")))

                    .andExpect(jsonPath("$.lst_ka_inf.ka_cod", nullValue()))
                    .andExpect(jsonPath("$.lst_ka_inf.ka_nm", nullValue()))
                    .andExpect(jsonPath("$.lst_ka_inf.hnk_flg", is("1")))
                    .andExpect(jsonPath("$.lst_ka_inf.def_flg", is("1")));
        }

    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        /**
         * <b>異常系: バリデーションエラー user_idが空</b>
         * <p>user_idパラメータが空文字の場合にバリデーションエラーが発生することを検証する。</p>
         * <p>HTTPステータス200 OKと共に、エラーコード400が返却されることを確認する。</p>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("バリデーションエラー user_idが空")
        void validationError_emptyUserId() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init")
                            .cookie(authCookie(hqToken))
                            .param("user_id", ""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("400")));
        }

        /**
         * <b>異常系: 認証エラー – AuthTokenなし</b>
         * <p>認証トークンが提供されない場合に認証エラーが発生することを検証する。</p>
         * <p>HTTPステータス200 OKと共に、エラーコード401が返却されることを確認する。</p>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("認証エラー AuthTokenなし")
        void authenticationError_missingAuthToken() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("401")));
        }

        /**
         * <b>異常系: ユーザIDがDBに存在しない場合</b>
         * <p>DBに存在しない場合にがエーラ発生することを検証する。</p>
         * <p>HTTPステータス200 OKと共に、コード404が返却されることを確認する。</p>
         * @throws Exception MockMvcの実行時に発生する例外
         */
        @Test
        @DisplayName("ユーザIDがDBに存在しない")
        void error_userIdNotFound() throws Exception {
            mockMvc.perform(get("/api/shoreKanriStatusList_init")
                            .cookie(authCookie(nonExistentUserToken))) // DBに存在しないuser_id
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("404")))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)))
                    .andExpect(jsonPath("$.lst_ksh_inf").doesNotExist())
                    .andExpect(jsonPath("$.lst_bu_inf").doesNotExist())
                    .andExpect(jsonPath("$.lst_stn_inf").doesNotExist())
                    .andExpect(jsonPath("$.lst_ka_inf").doesNotExist());
        }
    }

}