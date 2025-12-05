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

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/UpdatePatientControllerTest.sql")
class UpdatePatientControllerTest extends BaseControllerTest {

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
        @DisplayName("全項目を指定して患者情報を更新できること")
        void testUpdatePatient_Success_AllFields() throws Exception {
            // === 正常系ケース1: 全項目更新 ===
            // 解説: 存在する患者IDに対し、全ての更新可能項目を指定して更新処理を実行する。
            // DBの値がリクエスト通りに更新され、更新者・更新日時が正しく記録されることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "4001");
            requestBody.put("knjjh_iryokikan_mei", "更新後医療機関");
            requestBody.put("knjjh_iryokikan_dcf", "DCF111111");
            requestBody.put("shinryoka_mei", "更新後診療科");
            requestBody.put("ishi_mei", "更新後医師");
            requestBody.put("pt_id_for_hco", "PT111111");
            requestBody.put("knjjh_initial", "BB");
            requestBody.put("knjjh_sex", 2);
            requestBody.put("knjjh_birthday", "19901231");
            requestBody.put("knjjh_weight", 70);
            requestBody.put("kensa_1_mei", "検査後1");
            requestBody.put("kensa_1_umu", 0);
            requestBody.put("kensa_2_mei", "検査後2");
            requestBody.put("kensa_2_umu", 0);
            requestBody.put("sesshuzumi_wakuchin_mei", "ワクチン後");
            requestBody.put("sesshuzumi_wakuchin_umu", 0);
            requestBody.put("chiryoreki_mei", "治療歴後");
            requestBody.put("chiryoreki_umu", 0);
            requestBody.put("toyo_shoho_start_ymd", "20260101");
            requestBody.put("toyo_shoho_su", 2);
            requestBody.put("toyo_shoho_ryo", 200);
            requestBody.put("biko_1", "備考後1");
            requestBody.put("biko_2", "備考後2");
            requestBody.put("biko_3", "備考後3");
            requestBody.put("biko_4", "備考後4");
            requestBody.put("biko_5", "備考後5");

            // 更新前の更新日時を取得
            Map<String, Object> beforeUpdateRecord = jdbcTemplate.queryForMap("SELECT I_KSN_YMD FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '4001'");
            Date beforeKsnYmd = (Date) beforeUpdateRecord.get("I_KSN_YMD");

            // API呼び出し
            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの更新結果を確認
            Map<String, Object> updatedRecord = jdbcTemplate.queryForMap("SELECT * FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = '4001'");
            assertThat(updatedRecord.get("I_KNJJH_IRYOKIKAN_MEI")).isEqualTo("更新後医療機関");
            assertThat(updatedRecord.get("I_KNJJH_IRYOKIKAN_DCF")).isEqualTo("DCF111111");
            assertThat(updatedRecord.get("I_SHINRYOKA_MEI")).isEqualTo("更新後診療科");
            assertThat(updatedRecord.get("I_ISHI_MEI")).isEqualTo("更新後医師");
            assertThat(updatedRecord.get("I_PT_ID_FOR_HCO")).isEqualTo("PT111111");
            assertThat(updatedRecord.get("I_KNJJH_INITIAL")).isEqualTo("BB");
            assertThat(updatedRecord.get("I_KNJJH_SEX")).isEqualTo("2");
            assertThat(updatedRecord.get("I_KNJJH_BIRTHDAY")).isEqualTo("19901231");
            assertThat(updatedRecord.get("I_KNJJH_WEIGHT")).isEqualTo(new BigDecimal("70.0"));
            assertThat(updatedRecord.get("I_KENSA_1_MEI")).isEqualTo("検査後1");
            assertThat(updatedRecord.get("I_KENSA_1_UMU")).isEqualTo("0");
            assertThat(updatedRecord.get("I_KENSA_2_MEI")).isEqualTo("検査後2");
            assertThat(updatedRecord.get("I_KENSA_2_UMU")).isEqualTo("0");
            assertThat(updatedRecord.get("I_SESSHUZUMI_WAKUCHIN_MEI")).isEqualTo("ワクチン後");
            assertThat(updatedRecord.get("I_SESSHUZUMI_WAKUCHIN_UMU")).isEqualTo("0");
            assertThat(updatedRecord.get("I_CHIRYOREKI_MEI")).isEqualTo("治療歴後");
            assertThat(updatedRecord.get("I_CHIRYOREKI_UMU")).isEqualTo("0");
            assertThat(updatedRecord.get("I_TOYO_SHOHO_START_YMD")).isEqualTo("20260101");
            assertThat(updatedRecord.get("I_TOYO_SHOHO_SU")).isEqualTo(2);
            assertThat(updatedRecord.get("I_TOYO_SHOHO_RYO")).isEqualTo(200);
            assertThat(updatedRecord.get("I_BIKO_1")).isEqualTo("備考後1");
            assertThat(updatedRecord.get("I_BIKO_2")).isEqualTo("備考後2");
            assertThat(updatedRecord.get("I_BIKO_3")).isEqualTo("備考後3");
            assertThat(updatedRecord.get("I_BIKO_4")).isEqualTo("備考後4");
            assertThat(updatedRecord.get("I_BIKO_5")).isEqualTo("備考後5");
            assertThat(updatedRecord.get("I_KSN_ID")).isEqualTo(userId);
            assertThat((Date) updatedRecord.get("I_KSN_YMD")).isAfter(beforeKsnYmd);
        }
    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        @Test
        @DisplayName("必須パラメータ(knjjh_id)が未指定の場合、バリデーションエラーが返ること") // DisplayNameも変更
        void testUpdatePatient_Error_MissingParam_ReturnsBody500() throws Exception {
            // === 異常系ケース1: 必須パラメータ不足 ===
            // 解説: 必須パラメータ`knjjh_id`をリクエストに含めない。バリデーションエラーとして400 Bad Requestが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_iryokikan_mei", "医療機関"); // knjjh_id を含めない

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value())))) // 必須パラメータ不足はバリデーションエラーとして400 Bad Request
                    .andExpect(jsonPath("$.err_level", is("W"))); // エラーレベルはW (Warning)
        }

        @Test
        @DisplayName("存在しない患者IDを指定した場合、エラーが返ること")
        void testUpdatePatient_Error_NotFound_ReturnsBody500() throws Exception {
            // === 異常系ケース2: 対象レコード不在 ===
            // 解説: データベースに存在しない患者IDを指定する。更新件数0件となり、Service層で例外がスローされ、ボディ内で500エラーが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "9999"); // 存在しないID

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))))
                    .andExpect(jsonPath("$.err_level", is("E")));
        }

        @Test
        @DisplayName("別の企画IDで指定した場合、エラーが返ること")
        void testUpdatePatient_Error_WrongProject_ReturnsBody500() throws Exception {
            // === 異常系ケース3: 権限なし ===
            // 解説: 認可されない企画IDで実行する。SQLのWHERE句に一致せず更新件数0件となり、Service層で例外がスローされ、ボディ内で500エラーが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "4001"); // この患者は企画ID 12345 に所属

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", wrongToken)) // 企画ID 99999 のトークン
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))))
                    .andExpect(jsonPath("$.err_level", is("E")));
        }

        @Test
        @DisplayName("企画の有効期限が過去の場合、エラーが返ること")
        void testUpdatePatient_Error_KikakuExpired_Past() throws Exception {
            // === 異常系ケース4: 企画の有効期限切れ（過去） ===
            // 解説: 有効期限が過去に設定されている企画IDを含むトークンでAPIを呼び出す。
            //      Service層で有効期限切れが検知され、ボディ内で4043エラーが返ることを確認する。
            String expiredToken = generateToken(userId, 16, "10001"); // 期限切れ（過去）の企画ID
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-EXPIRED-PAST");

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", expiredToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("4043")))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("企画の有効期間が未来の場合、エラーが返ること")
        void testUpdatePatient_Error_KikakuExpired_Future() throws Exception {
            // === 異常系ケース5: 企画の有効期間外（未来） ===
            // 解説: 有効期間が未来に設定されている企画IDを含むトークンでAPIを呼び出す。
            //      Service層で有効期間外と判断され、ボディ内で4043エラーが返ることを確認する。
            String futureToken = generateToken(userId, 16, "10002"); // 有効期間（未来）の企画ID
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-EXPIRED-FUTURE");

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", futureToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("4043")))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }
    }

    @Nested
    @DisplayName("バリデーションエラーテスト")
    class ValidationTests {

        @Test
        @DisplayName("医療機関DCFコード(knjjh_iryokikan_dcf)が半角英数字以外の場合、バリデーションエラーが返ること")
        void testUpdatePatient_ValidationError_KnjjhIryokikanDcfInvalid() throws Exception {
            // === 異常系ケース4: バリデーションエラー ===
            // 解説: 半角英数字のみ許容するknjjh_iryokikan_dcfに不適当な値を入れる。
            // バリデーションエラーとして400 Bad Requestが返ることを確認する。
            // 他の項目も同様の処理のため、この1件で代表して処理を確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "4001"); // 有効な患者ID
            requestBody.put("knjjh_iryokikan_dcf", "DCF-123!"); // 無効な文字を含む

            mockMvc.perform(post("/api/patientID_update")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk()) // APIは常に200 OKを返す
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value())))) // バリデーションエラーは400 Bad Request
                    .andExpect(jsonPath("$.err_level", is("W"))); // エラーレベルはW (Warning)
        }
    }
}
