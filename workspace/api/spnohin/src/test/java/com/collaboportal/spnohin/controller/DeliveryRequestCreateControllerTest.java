package com.collaboportal.spnohin.controller;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.model.DeliveryRequestCreateRequestParameter;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.collaboportal.spnohin.repository.DeliveryRequestCreateMapper;
import org.springframework.boot.test.mock.mockito.SpyBean;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

/**
 * 納品可否依頼登録API（/api/deliveryRequest_register）のテストクラス。
 * 正常系・異常系の各パターンを検証する。
 */
@Transactional
@Sql("/sql/DeliveryRequestCreateControllerTest.sql")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DeliveryRequestCreateControllerTest extends BaseControllerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @SpyBean
    private DeliveryRequestCreateMapper deliveryRequestCreateMapper;

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken("USER001", 4, "12345");
    }

    // ===================================
    // 正常系テスト (Normal Cases)
    // ===================================

    /**
     * 【正常系】自動判断ロジック（初回）で登録が成功することを確認する（必須項目のみ）。
     */
    @Test
    @Order(1)
    @DisplayName("【正常系】自動判断（初回）で登録成功")
    void createDeliveryRequest_autoDecision_firstTime_minimal_success() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setShokai_or_nikaime_kbn("1"); // 初回
        request.setTok_cod("789");
        request.setToyo_vial_count(1);

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));

        // --- Verify ---
        // 直近で登録された同一患者×企画IDの1件を拾って判定値を検証
        String sql = """
            SELECT TOP 1 I_NOHIN_KAHI_HANDAN_KEKKA
            FROM sp_nohin.TR_SP_CHUMON
            WHERE I_KNJJH_ID = ? AND I_KIKAKU_ID = ?
            ORDER BY I_TRK_YMD DESC, I_KSN_YMD DESC, I_NOHINKAHI_JOHO_ID DESC
            """;
        Integer kekka = jdbcTemplate.queryForObject(sql, Integer.class, "PATIENT123", 12345);
        assertEquals(0, kekka); // 初回は未判断
    }

    /**
     * 【正常系】自動判断ロジック（2回目以降）で登録が成功することを確認する。
     */
    @Test
    @Order(2)
    @DisplayName("【正常系】自動判断（2回目以降）で登録成功")
    void createDeliveryRequest_success_autoDecision() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setShokai_or_nikaime_kbn("2"); // 2回目以降
        request.setTok_cod("789");
        request.setToyo_vial_count(1);

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));

        // --- Verify ---
        String sql = """
            SELECT TOP 1 I_NOHIN_KAHI_HANDAN_KEKKA
            FROM sp_nohin.TR_SP_CHUMON
            WHERE I_KNJJH_ID = ? AND I_KIKAKU_ID = ?
            ORDER BY I_TRK_YMD DESC, I_KSN_YMD DESC, I_NOHINKAHI_JOHO_ID DESC
            """;
        Integer kekka = jdbcTemplate.queryForObject(sql, Integer.class, "PATIENT123", 12345);
        assertEquals(1, kekka); // 2回目以降は納品可
    }

    /**
     * 【正常系】自動判断なしの場合に「未判断」で登録されることを確認する。
     */
    @Test
    @Order(3)
    @DisplayName("【正常系】自動判断なしで登録成功")
    void createDeliveryRequest_noAutoDecision_success() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("54321");
        request.setKnjjh_id("PATIENT789");
        request.setShokai_or_nikaime_kbn("2");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));

        // --- Verify ---
        String sql = """
            SELECT TOP 1 I_NOHIN_KAHI_HANDAN_KEKKA
            FROM sp_nohin.TR_SP_CHUMON
            WHERE I_KNJJH_ID = ? AND I_KIKAKU_ID = ?
            ORDER BY I_TRK_YMD DESC, I_KSN_YMD DESC, I_NOHINKAHI_JOHO_ID DESC
            """;
        Integer kekka = jdbcTemplate.queryForObject(sql, Integer.class, "PATIENT789", 54321);
        assertEquals(0, kekka); // 自動判断OFFは未判断
    }


    /**
     * 【正常系】全項目を正しく設定した場合、登録が成功することを確認する。
     */
    @Test
    @Order(4)
    @DisplayName("【正常系】全項目設定で登録成功")
    void createDeliveryRequest_allFields_success() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setShoho_moto_iryokikan_mei("テスト医療機関");
        request.setShoho_moto_dcf_cod("123456789");
        request.setNb_syhcd_new("456");
        request.setToyo_vial_count(10);
        request.setJuhachu_ymd("20251002");
        request.setTok_cod("789");
        request.setShinryoka_mei("Cardiology");
        request.setIshi_mei("山田太郎");
        request.setJan_cod("4987123456789");
        request.setSeihin_mei("Test-Drug");
        request.setKikaku_yoryo("100mg");
        request.setKibo_shoho_yotei_ymd("20251002");
        request.setShiten_tanto_mei("Test Branch");
        request.setTok_tel_no("03-1234-5678");
        request.setTok_fax_no("03-1234-5679");
        request.setToyo_yotei_ymd("20251003");
        request.setEndoyuza_shisetsu_mei("End User Facility");
        request.setNohin_kahi_handan_kekka_hosoku("N/A");
        request.setBiko1("Remark 1");
        request.setBiko2("Remark 2");
        request.setBiko3("Remark 3");
        request.setBiko4("Remark 4");
        request.setBiko5("Remark 5");
        request.setShokai_or_nikaime_kbn("1");

        Date beforeExecution = new Date();
        Thread.sleep(1);

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));

        // --- Verify ---
        String sql = """
            SELECT TOP 1 *
            FROM sp_nohin.TR_SP_CHUMON
            WHERE I_KNJJH_ID = ? AND I_KIKAKU_ID = ?
            ORDER BY I_TRK_YMD DESC, I_KSN_YMD DESC, I_NOHINKAHI_JOHO_ID DESC
            """;
        Map<String, Object> createdRecord = jdbcTemplate.queryForMap(sql, "PATIENT123", 12345);

        assertEquals(request.getKikaku_id(), String.valueOf(createdRecord.get("I_KIKAKU_ID")));
        assertEquals(request.getKnjjh_id(), createdRecord.get("I_KNJJH_ID"));
        assertEquals("0", String.valueOf(createdRecord.get("I_NOHIN_KAHI_HANDAN_KEKKA"))); // 初回なので未判断
        assertEquals(request.getShoho_moto_iryokikan_mei(), createdRecord.get("I_SHOHO_MOTO_IRYOKIKAN_MEI"));
        assertEquals(request.getShoho_moto_dcf_cod(), createdRecord.get("I_SHOHO_MOTO_DCF_COD"));
        assertEquals(request.getShinryoka_mei(), createdRecord.get("I_SHINRYOKA_MEI"));
        assertEquals(request.getIshi_mei(), createdRecord.get("I_ISHI_MEI"));
        assertEquals(request.getNb_syhcd_new(), createdRecord.get("I_NB_SYHCD_NEW"));
        assertEquals(request.getJan_cod(), createdRecord.get("I_JAN_COD"));
        assertEquals(request.getSeihin_mei(), createdRecord.get("I_SEIHIN_MEI"));
        assertEquals(request.getKikaku_yoryo(), createdRecord.get("I_KIKAKU_YORYO"));
        assertEquals(request.getToyo_vial_count(), ((Number) createdRecord.get("I_TOYO_VIAL_COUNT")).intValue());
        assertEquals(request.getJuhachu_ymd(), createdRecord.get("I_JUHACHU_YMD"));
        assertEquals(request.getKibo_shoho_yotei_ymd(), createdRecord.get("I_KIBO_SHOHO_YOTEI_YMD"));
        assertEquals(request.getToyo_yotei_ymd(), createdRecord.get("I_TOYO_YOTEI_YMD"));
        assertEquals(request.getTok_cod(), createdRecord.get("I_TOK_COD"));
        assertEquals("Test Customer", createdRecord.get("I_TOK_RYK_MEI_KJ"));
        assertEquals(request.getShiten_tanto_mei(), createdRecord.get("I_SHITEN_TANTO_MEI"));
        assertEquals(request.getTok_tel_no(), createdRecord.get("I_TOK_TEL_NO"));
        assertEquals(request.getTok_fax_no(), createdRecord.get("I_TOK_FAX_NO"));
        assertEquals(request.getEndoyuza_shisetsu_mei(), createdRecord.get("I_ENDOYUZA_SHISETSU_MEI"));
        assertEquals(request.getNohin_kahi_handan_kekka_hosoku(), createdRecord.get("I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU"));
        assertEquals(null, createdRecord.get("I_IRAISAKIHENO_RENRAKU"));
        assertEquals(request.getBiko1(), createdRecord.get("I_BIKO_1"));
        assertEquals(request.getBiko2(), createdRecord.get("I_BIKO_2"));
        assertEquals(request.getBiko3(), createdRecord.get("I_BIKO_3"));
        assertEquals(request.getBiko4(), createdRecord.get("I_BIKO_4"));
        assertEquals(request.getBiko5(), createdRecord.get("I_BIKO_5"));
        assertEquals("0", String.valueOf(createdRecord.get("I_TORIKESHI_STATUS")));
        assertEquals("0", String.valueOf(createdRecord.get("I_TORIKESHI_SURYO")));
        assertEquals("0", String.valueOf(createdRecord.get("I_SP_HANBAIJISSEKI_HIMODUKE_STATUS")));
        assertEquals("0", String.valueOf(createdRecord.get("I_EMAIL_SEND_STATUS1")));
        assertEquals("0", String.valueOf(createdRecord.get("I_EMAIL_SEND_STATUS2")));
        assertEquals("0", String.valueOf(createdRecord.get("I_EMAIL_SEND_STATUS3")));
        assertEquals("USER001", createdRecord.get("I_TRK_ID"));
        assertEquals("USER001", createdRecord.get("I_KSN_ID"));
        assertNotNull(createdRecord.get("I_TRK_YMD"));
        assertNotNull(createdRecord.get("I_KSN_YMD"));
        assertTrue(((Date) createdRecord.get("I_TRK_YMD")).after(beforeExecution));
        assertTrue(((Date) createdRecord.get("I_KSN_YMD")).after(beforeExecution));
    }

    // ===================================
    // 異常系テスト (Abnormal Cases)
    // ===================================

    /**
     * 【異常系】注文数が0の場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @Order(5)
    @DisplayName("【異常系】注文数0でエラー（Service）")
    void createDeliveryRequest_validationError_toyoVialCountZero() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setJuhachu_ymd("20251001");
        request.setToyo_vial_count(0);
        request.setShokai_or_nikaime_kbn("1");
        request.setTok_cod("789");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()));
    }

        /**
     * 【異常系】患者IDが未設定の場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @Order(6)
    @DisplayName("【異常系】患者ID未設定でエラー")
    void createDeliveryRequest_validationError_missingField() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setJuhachu_ymd("20251001");
        request.setShokai_or_nikaime_kbn("1");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】存在しない患者IDを指定した場合、エラーとなることを確認する。
     */
    @Test
    @Order(7)
    @DisplayName("【異常系】存在しない患者IDでエラー")
    void createDeliveryRequest_patientNotFound() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("UNKNOWN_PATIENT");
        request.setJuhachu_ymd("20251001");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.PATIENT_ID_NOT_FOUND_FOR_PATIENT_ERROR.getInternalErrorCode()));
    }

    /**
     * 【異常系】存在しない得意先コードを指定した場合、エラーとなることを確認する。
     */
    @Test
    @Order(9)
    @DisplayName("【異常系】存在しない得意先コードでエラー")
    void createDeliveryRequest_tokuiSakiNotFound() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setJuhachu_ymd("20251001");
        request.setTok_cod("9999999");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.TOK_COD_NOT_FOUND_ERROR.getInternalErrorCode()));
    }
    
    /**
     * 【異常系】無効な形式の得意先コードを指定した場合、エラーとなることを確認する。
     */
    @Test
    @Order(10)
    @DisplayName("【異常系】無効な形式の得意先コードでエラー（DTO）")
    void createDeliveryRequest_validationError_invalidTokCodPattern() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setJuhachu_ymd("20251001");
        request.setTok_cod("INVALID");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】登録が0件で終了した場合にエラーとなることを確認する。
     */
    @Test
    @Order(11)
    @DisplayName("【異常系】登録0件でエラー")
    void createDeliveryRequest_zeroInsert() throws Exception {
        doReturn(0).when(deliveryRequestCreateMapper).insert(any(DeliveryRequestCreateRequestParameter.class), any(String.class));

        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("12345");
        request.setKnjjh_id("PATIENT123");
        request.setJuhachu_ymd("20251001");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()));
    }

    /**
     * 【異常系】
     * 必須項目が一切未設定で、任意項目のみ設定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @Order(12)
    @DisplayName("【異常系】必須項目が一切未設定でエラー")
    void createDeliveryRequest_validationError_allMandatoryFieldsMissing() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        // 必須項目を一切設定せず、任意項目のみ設定する
        request.setShinryoka_mei("Dermatology"); // 任意項目

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】
     * 存在しない企画IDを入力した場合、エラーとなることを確認する。
     */
    @Test
    @Order(13)
    @DisplayName("【異常系】存在しない企画IDでエラー")
    void createDeliveryRequest_error_nonExistentKikakuId() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("99999");// 存在しない企画ID
        request.setKnjjh_id("PATIENT123");
        request.setJuhachu_ymd("20251001");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.PATIENT_ID_NOT_FOUND_FOR_PATIENT_ERROR.getInternalErrorCode()));
    }

    /**
     * 【異常系】企画の有効期限が過去の場合、エラーとなることを確認する。
     */
    @Test
    @Order(14)
    @DisplayName("【異常系】企画の有効期限切れ（過去）でエラー")
    void createDeliveryRequest_error_kikakuExpired_past() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("10001"); // 期限切れ（過去）の企画ID
        request.setKnjjh_id("PATIENT_EXPIRED_1");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.KIKAKU_EXPIRED_ERROR.getInternalErrorCode()));
    }

    /**
     * 【異常系】企画の有効期間が未来の場合、エラーとなることを確認する。
     */
    @Test
    @Order(15)
    @DisplayName("【異常系】企画の有効期間外（未来）でエラー")
    void createDeliveryRequest_error_kikakuExpired_future() throws Exception {
        DeliveryRequestCreateRequestParameter request = new DeliveryRequestCreateRequestParameter();
        request.setKikaku_id("10002"); // 有効期間（未来）の企画ID
        request.setKnjjh_id("PATIENT_EXPIRED_2");
        request.setTok_cod("789");
        request.setToyo_vial_count(1);
        request.setShokai_or_nikaime_kbn("1");

        mockMvc.perform(post("/api/deliveryRequest_register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.KIKAKU_EXPIRED_ERROR.getInternalErrorCode()));
    }
}