package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/DeletePatientControllerTest.sql")
class DeletePatientControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String token;
    private String wrongToken;
    private final String userId = "test-user-id";

    @BeforeEach
    void setUp() {
        // テスト全体で使用するトークンを生成
        token = generateToken(userId, 16, "12345");
        wrongToken = generateToken(userId, 16, "99999");
    }

    @Nested
    @DisplayName("正常系テスト")
    class SuccessTests {

        @Test
        @DisplayName("存在する患者IDを指定した場合、論理削除が成功すること")
        void testDeletePatient_Success() throws Exception {
            // === 正常系ケース1: 存在する患者IDの論理削除 ===
            // 解説: 正しい企画IDと存在する患者ID（未削除）を指定し、対象レコードの削除日・更新者が正しく更新されることを確認する。
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "3001");

            // 更新前の更新日時を取得
            Date beforeUpdateDate = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3001'", Date.class);

            // 更新前の更新者IDを確認
            String beforeUpdateUser = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_ID FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3001'", String.class);
            assertThat(beforeUpdateUser).isEqualTo("test-user");

            mockMvc.perform(post("/api/patientID_delete")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの更新結果を確認
            Date deleteDate = jdbcTemplate.queryForObject(
                    "SELECT I_KNJJH_DLT_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3001'", Date.class);
            assertThat(deleteDate).isNotNull();

            String updateUser = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_ID FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3001'", String.class);
            assertThat(updateUser).isEqualTo(userId);

            // 更新日の確認を追加
            Date afterUpdateDate = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3001'", Date.class);
            assertThat(afterUpdateDate).isAfter(beforeUpdateDate);
        }

        @Test
        @DisplayName("既に削除済みの患者IDを指定した場合、再度更新され成功すること")
        void testDeletePatient_AlreadyDeleted_ReturnsSuccess() throws Exception {
            // === 正常系ケース2: 削除済み患者IDの再削除 ===
            // 解説: 既に論理削除されている患者IDを再度指定する。SQLに削除済み判定がないため、削除日等が再度更新（1件更新）され、正常終了することを確認する。
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "3003");

            // 更新前の更新日時を取得
            Date beforeUpdateDate = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3003'", Date.class);

            mockMvc.perform(post("/api/patientID_delete")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの更新結果を確認
            Date afterUpdateDate = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3003'", Date.class);
            assertThat(afterUpdateDate).isAfter(beforeUpdateDate);

            String updateUser = jdbcTemplate.queryForObject(
                    "SELECT I_KSN_ID FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '3003'", String.class);
            assertThat(updateUser).isEqualTo(userId);
        }
    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        @Test
        @DisplayName("必須パラメータ(knjjh_id)が未指定の場合、エラーが返ること")
        void testDeletePatient_Error_MissingParam_ReturnsBody400() throws Exception {
            // === 異常系ケース1: 必須パラメータ不足 ===
            // 解説: 必須パラメータ`knjjh_id`をリクエストに含めない。バリデーションエラーとなり、ボディ内で400エラーが返ることを確認する。
            mockMvc.perform(post("/api/patientID_delete")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("存在しない患者IDを指定した場合、エラーが返ること")
        void testDeletePatient_Error_NotFound_ReturnsBody500() throws Exception {
            // === 異常系ケース2: 対象レコード不在 ===
            // 解説: データベースに存在しない患者IDを指定する。更新件数0件となり、Service層で例外がスローされ、ボディ内で500エラーが返ることを確認する。
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "9999");

            mockMvc.perform(post("/api/patientID_delete")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))))
                    .andExpect(jsonPath("$.err_level", is("E")));
        }

        @Test
        @DisplayName("別の企画IDで指定した場合、エラーが返ること")
        void testDeletePatient_Error_WrongProject_ReturnsBody500() throws Exception {
            // === 異常系ケース3: 権限なし ===
            // 解説: 認可されない企画IDで実行する。SQLのWHERE句に一致せず更新件数0件となり、Service層で例外がスローされ、ボディ内で500エラーが返ることを確認する。
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "3001"); // この患者は企画ID 12345 に所属

            mockMvc.perform(post("/api/patientID_delete")
                            .cookie(new Cookie("AuthToken", wrongToken)) // 企画ID 99999 のトークン
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))))
                    .andExpect(jsonPath("$.err_level", is("E")));
        }
    }
}
