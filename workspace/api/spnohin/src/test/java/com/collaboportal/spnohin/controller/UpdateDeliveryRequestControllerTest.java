package com.collaboportal.spnohin.controller;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.model.UpdateDeliveryRequestRequestParameter;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

/**
 * 納品可否依頼修正API（/api/deliveryRequest_update）のテストクラス。
 * 正常系・異常系の各パターンを検証する。
 */
@Transactional
@Sql("/sql/UpdateDeliveryRequestControllerTest.sql")
class UpdateDeliveryRequestControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * テスト用の完全なリクエストパラメータを生成する。
     *
     * @return UpdateDeliveryRequestRequestParameter オブジェクト
     */
    private UpdateDeliveryRequestRequestParameter createFullRequest() {
        UpdateDeliveryRequestRequestParameter request = new UpdateDeliveryRequestRequestParameter();
        request.setNohinkahi_joho_id("E2A7561E-9F34-4E3A-9A6E-3F7A5B5A0A11");
        request.setShoho_moto_iryokikan_mei("医療機関名");
        request.setShoho_moto_dcf_cod("111222333");
        request.setNb_syhcd_new("1234567");
        request.setToyo_vial_count(20);
        request.setJuhachu_ymd("20251008");
        request.setTok_cod("123");
        request.setShinryoka_mei("UPDATED_DEPT");
        request.setIshi_mei("医師名");
        request.setJan_cod("4987999999999");
        request.setSeihin_mei("UPDATED PRODUCT");
        request.setKikaku_yoryo("UPDATED SPEC");
        request.setKibo_shoho_yotei_ymd("20251020");
        request.setShiten_tanto_mei("UPDATED STAFF");
        request.setTok_tel_no("03-9999-9999");
        request.setTok_fax_no("03-8888-8888");
        request.setToyo_yotei_ymd("20251025");
        request.setEndoyuza_shisetsu_mei("UPDATED FACILITY");
        request.setNohin_kahi_handan_kekka_hosoku("UPDATED_HOSOKU");
        request.setBiko1("UPDATED BIKO1");
        request.setBiko2("UPDATED BIKO2");
        request.setBiko3("UPDATED BIKO3");
        request.setBiko4("UPDATED BIKO4");
        request.setBiko5("UPDATED BIKO5");
        return request;
    }

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken("USER001", 4);
    }
    
    /**
     * 【正常系】
     * 更新した全項目が正しくデータベースに保存されているかを確認する。
     */
    @Test
    @DisplayName("【正常系】更新内容の完全性検証")
    void updateDeliveryRequest_verifyAllFieldsUpdated_success() throws Exception {
        // --- 前準備 ---
        String token = generateToken("USER002", 4);
        UpdateDeliveryRequestRequestParameter request = createFullRequest();

        // 1. 更新前の更新日時を取得
        String originalSql = "SELECT I_KSN_YMD FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?";
        Date originalKsnYmd = jdbcTemplate.queryForObject(originalSql, Date.class, request.getNohinkahi_joho_id());
        
        // 更新日時を確実に変更するため、1ミリ秒待機する
        Thread.sleep(1); 

        // --- 実行 ---
        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));

        // --- 検証 ---
        String sql = "SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?";
        Map<String, Object> updatedRecord = jdbcTemplate.queryForMap(sql, request.getNohinkahi_joho_id());

        assertEquals(request.getShoho_moto_iryokikan_mei(), updatedRecord.get("I_SHOHO_MOTO_IRYOKIKAN_MEI"));
        assertEquals(request.getShoho_moto_dcf_cod(), updatedRecord.get("I_SHOHO_MOTO_DCF_COD"));
        assertEquals(request.getNb_syhcd_new(), updatedRecord.get("I_NB_SYHCD_NEW"));
        assertEquals(request.getToyo_vial_count(), ((Number) updatedRecord.get("I_TOYO_VIAL_COUNT")).intValue());
        assertEquals(request.getJuhachu_ymd(), updatedRecord.get("I_JUHACHU_YMD"));
        assertEquals(request.getTok_cod(), updatedRecord.get("I_TOK_COD"));
        assertEquals("テスト得意先２", updatedRecord.get("I_TOK_RYK_MEI_KJ"));  
        assertEquals(request.getShinryoka_mei(), updatedRecord.get("I_SHINRYOKA_MEI"));
        assertEquals(request.getIshi_mei(), updatedRecord.get("I_ISHI_MEI"));
        assertEquals(request.getJan_cod(), updatedRecord.get("I_JAN_COD"));
        assertEquals(request.getSeihin_mei(), updatedRecord.get("I_SEIHIN_MEI"));
        assertEquals(request.getKikaku_yoryo(), updatedRecord.get("I_KIKAKU_YORYO"));
        assertEquals(request.getKibo_shoho_yotei_ymd(), updatedRecord.get("I_KIBO_SHOHO_YOTEI_YMD"));
        assertEquals(request.getShiten_tanto_mei(), updatedRecord.get("I_SHITEN_TANTO_MEI"));
        assertEquals(request.getTok_tel_no(), updatedRecord.get("I_TOK_TEL_NO"));
        assertEquals(request.getTok_fax_no(), updatedRecord.get("I_TOK_FAX_NO"));
        assertEquals(request.getToyo_yotei_ymd(), updatedRecord.get("I_TOYO_YOTEI_YMD"));
        assertEquals(request.getEndoyuza_shisetsu_mei(), updatedRecord.get("I_ENDOYUZA_SHISETSU_MEI"));
        assertEquals(request.getNohin_kahi_handan_kekka_hosoku(), updatedRecord.get("I_NOHIN_KAHI_HANDAN_KEKKA_HOSOKU"));
        assertEquals(request.getBiko1(), updatedRecord.get("I_BIKO_1"));
        assertEquals(request.getBiko2(), updatedRecord.get("I_BIKO_2"));
        assertEquals(request.getBiko3(), updatedRecord.get("I_BIKO_3"));
        assertEquals(request.getBiko4(), updatedRecord.get("I_BIKO_4"));
        assertEquals(request.getBiko5(), updatedRecord.get("I_BIKO_5"));
        assertEquals("0", String.valueOf(updatedRecord.get("I_NOHIN_KAHI_HANDAN_KEKKA")));
        assertEquals("USER002", updatedRecord.get("I_KSN_ID"));
        Date updatedKsnYmd = (Date) updatedRecord.get("I_KSN_YMD");
        assertTrue(updatedKsnYmd.after(originalKsnYmd), "更新日時が更新されていません。");
        assertEquals("0", String.valueOf(updatedRecord.get("I_EMAIL_SEND_STATUS1")));
    }

    /**
     * 【正常系】
     * 必須項目のみで更新が成功することを確認する。
     */
    @Test
    @DisplayName("【正常系】最小限の項目での部分更新の成功")
    void updateDeliveryRequest_minimalPartialUpdate_success() throws Exception {
        UpdateDeliveryRequestRequestParameter request = new UpdateDeliveryRequestRequestParameter();
        
        // --- 前置チェックを通過するために必須な項目 ---
        request.setNohinkahi_joho_id("E2A7561E-9F34-4E3A-9A6E-3F7A5B5A0A11"); // 更新対象のID
        request.setToyo_vial_count(10);    // 注文数チェックに必要
        request.setTok_cod("789");                // 得意先存在チェックに必要

        // --- 更新したい項目 ---
        request.setBiko1("MINIMAL UPDATE TEST");

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(200));
    }
    
    /**
     * 【異常系】
     * 全ての必須項目が未設定の場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】全必須項目が未設定でエラー")
    void updateDeliveryRequest_validationError_allMandatoryFieldsMissing() throws Exception {
        UpdateDeliveryRequestRequestParameter request = new UpdateDeliveryRequestRequestParameter();

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】
     * 注文数に0を設定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】注文数0でエラー")
    void updateDeliveryRequest_validationError_toyoVialCountZero() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        request.setToyo_vial_count(0);

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】
     * 注文数にnullを設定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】注文数nullでエラー")
    void updateDeliveryRequest_validationError_toyoVialCountNull() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        request.setToyo_vial_count(null);

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】
     * 存在しない得意先コードを指定した場合、エラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】存在しない得意先コードでエラー")
    void updateDeliveryRequest_tokuiSakiNotFound() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        request.setTok_cod("9999999");

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.TOK_COD_NOT_FOUND_ERROR.getInternalErrorCode()));
    }

    /**
     * 【異常系】
     * 無効な得意先コードを指定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】無効な得意先コードでエラー")
    void updateDeliveryRequest_error_tokuisakiInvalid() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        request.setTok_cod("INV_TOK");

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    
    /**
     * 【異常系】
     * 得意先コードにnullを設定した場合、バリデーションエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】得意先コードnullでエラー")
    void updateDeliveryRequest_validationError_nullTokCod() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        request.setTok_cod(null);

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(400));
    }

    /**
     * 【異常系】
     * 更新対象のレコードが存在せず、更新が0件で終了した場合にエラーとなることを確認する。
     */
    @Test
    @DisplayName("【異常系】更新0件でエラー")
    void updateDeliveryRequest_zeroUpdates() throws Exception {
        UpdateDeliveryRequestRequestParameter request = createFullRequest();
        // 存在しないが、UNIQUEIDENTIFIERとして有効な形式のIDを指定する
        request.setNohinkahi_joho_id("00000000-0000-0000-0000-000000000000"); 

        mockMvc.perform(post("/api/deliveryRequest_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value(
                        InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()));
    }

}
