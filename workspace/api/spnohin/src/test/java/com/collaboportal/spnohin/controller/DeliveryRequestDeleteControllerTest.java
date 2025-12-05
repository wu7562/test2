package com.collaboportal.spnohin.controller;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/DeliveryRequestDeleteControllerTest.sql")
class DeliveryRequestDeleteControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;
    private final String userId = "test-user-id";

    @BeforeEach
    void setUp() {
        token = generateToken(userId, 4, "1");
    }

    private static final String URL = "/api/deliveryRequest_delete";

    /**
     * 正常系テスト
     * <p>
     * 納品可否判断結果が「2:差し戻し」のデータを削除できることを確認する。
     * </p>
     */
    @Test
    void testDeleteDeliveryRequest_Success() throws Exception {
        String successId = "success-id-01";
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("nohinkahi_joho_id", successId);

        mockMvc.perform(post(URL)
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));
    }

    /**
     * 異常系テスト：対象データ無し
     * <p>
     * 存在しないIDを指定した場合、0件更新エラー（RECORD_NOT_FOUND_ERROR）が返ることを確認する。
     * </p>
     */
    @Test
    void testDeleteDeliveryRequest_Failure_NotFound() throws Exception {
        String notFoundId = "not-found-id-01";
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("nohinkahi_joho_id", notFoundId);

        mockMvc.perform(post(URL)
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.RECORD_NOT_FOUND_ERROR.getInternalErrorCode()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }

    /**
     * 異常系テスト：ステータス不一致
     * <p>
     * 納品可否判断結果が「2:差し戻し」でないデータを指定した場合、0件更新エラー（RECORD_NOT_FOUND_ERROR）が返ることを確認する。
     * </p>
     */
    @Test
    void testDeleteDeliveryRequest_Failure_WrongStatus() throws Exception {
        String wrongStatusId = "fail-id-wrong-status-01";
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("nohinkahi_joho_id", wrongStatusId);

        mockMvc.perform(post(URL)
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.RECORD_NOT_FOUND_ERROR.getInternalErrorCode()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }

    /**
     * 異常系テスト：バリデーションエラー
     * <p>
     * リクエストのIDを空にした場合、バリデーションエラー（BAD_REQUEST）が返ることを確認する。
     * </p>
     */
    @Test
    void testDeleteDeliveryRequest_Failure_Validation() throws Exception {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("nohinkahi_joho_id", "");

        mockMvc.perform(post(URL)
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }
}
