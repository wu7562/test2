package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.DecideDeliveryRequestParameter;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 納品可否依頼判断API（/api/deliveryRequest_decide）のテストクラス。
 */
@Transactional
@Sql("/sql/DecideDeliveryRequestControllerTest.sql")
class DecideDeliveryRequestControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * テスト用の完全なリクエストパラメータを生成する。
     *
     * @return DecideDeliveryRequestParameter オブジェクト
     */
    private DecideDeliveryRequestParameter createFullRequest() {
        DecideDeliveryRequestParameter request = new DecideDeliveryRequestParameter();
        request.setNohinkahi_joho_id("00000000-0000-0000-0000-000000000001");
        request.setNohin_kahi_handan_kekka(1); // 1:納品可
        request.setIraisakiheno_renraku("全ての条件を満たしています。");
        return request;
    }

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken("TEST_USER", 8, "12345");
    }

    /**
     * 【正常系】全項目設定で成功
     * 全ての項目（必須＋任意）を設定してAPI呼び出しが成功することを確認する。
     */
    @Test
    @DisplayName("【正常系】全項目設定で成功")
    void decideDeliveryRequest_full_success() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        request.setNohin_kahi_handan_kekka(1); // 納品可

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));
    }

    /**
     * 【正常系】必須項目のみで成功
     * 必須項目のみを設定してAPI呼び出しが成功することを確認する。
     */
    @Test
    @DisplayName("【正常系】必須項目のみで成功")
    void decideDeliveryRequest_requiredOnly_success() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        // 任意項目をnullにする
        request.setIraisakiheno_renraku(null);
        request.setNohin_kahi_handan_kekka(2); // 納品不可

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));
    }

    /**
     * 【異常系】必須項目（ID）未設定でエラー
     * 必須項目である納品可否判断情報内部IDが未設定の場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】必須項目（ID）未設定でエラー")
    void decideDeliveryRequest_error_missingId() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        request.setNohinkahi_joho_id(null);

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
.andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】必須項目（判断結果）未設定でエラー
     * 必須項目である納品可否判断結果が未設定の場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】必須項目（判断結果）未設定でエラー")
    void decideDeliveryRequest_error_missingDecision() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        request.setNohin_kahi_handan_kekka(null);

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】存在しないIDでエラー
     * 存在しない納品可否判断情報内部IDを指定した場合、エラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】存在しないIDでエラー")
    void decideDeliveryRequest_error_nonExistentId() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        request.setNohinkahi_joho_id("00000000-0000-0000-0000-000000000002");

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(500)); 
    }

    /**
     * 【異常系】不正な判断結果でエラー
     * 納品可否判断結果に不正な値（例: 9）を設定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】不正な判断結果でエラー")
    void decideDeliveryRequest_error_invalidDecisionKbn() throws Exception {
        DecideDeliveryRequestParameter request = createFullRequest();
        request.setNohin_kahi_handan_kekka(9); // 不正な値

        mockMvc.perform(post("/api/deliveryRequest_decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }
}