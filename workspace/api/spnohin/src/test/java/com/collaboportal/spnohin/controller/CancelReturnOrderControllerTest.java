package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.CancelReturnOrderRequestParameter;
import com.collaboportal.spnohin.repository.CancelReturnOrderMapper;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 受注取消・返品API (/api/order_cancel_return) のコントローラーテストクラス。
 */
@Transactional
@Sql("/sql/CancelReturnOrderControllerTest.sql")
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
class CancelReturnOrderControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private CancelReturnOrderMapper cancelReturnOrderMapper;

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken("test-user", 16, "12345");
    }

    // ====================================================================================================
    // 受注取消 (sousa_kbn = 1)
    // ====================================================================================================

    // === 受注取消 正常系ケース1: 部分取消 ===
    // 解説: 注文の一部を受注取消する。
    //       APIが正常終了(200 OK)し、TR_SP_CHUMONテーブルの取消ステータスが「1:部分取消」になり、
    //       指定した取消数量が記録されることを確認する（納品可否判断結果、メーカー通知フラグは変更されない）。
    @Test
    @DisplayName("正常系: 受注取消（部分取消）")
    void testCancelOrder_Partial_Success() throws Exception {
        String nohinkahiJohoId = "CHUMON001";
        int torikeshiSu = 3;

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, String.valueOf(torikeshiSu), 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        // DB検証
        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?", nohinkahiJohoId);
        assertEquals("1", result.get("i_torikeshi_status")); // 1:部分取消
        assertEquals(torikeshiSu, result.get("i_torikeshi_suryo"));
        assertEquals("1", result.get("i_nohin_kahi_handan_kekka")); // 1:納品可 (変更なし)
        assertEquals("1", result.get("i_email_send_status3"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 受注取消 正常系ケース2: 全取消 ===
    // 解説: 注文の全てを受注取消する（全取消フラグを使用）。
    //       APIが正常終了(200 OK)し、TR_SP_CHUMONテーブルの取消ステータスが「2:全取消」になり、
    //       取消数量が元の注文数と同じになることを確認する。
    @Test
    @DisplayName("正常系: 受注取消（全取消）")
    void testCancelOrder_Full_Success() throws Exception {
        String nohinkahiJohoId = "CHUMON002";

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, null, 1, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?", nohinkahiJohoId);
        assertEquals("2", result.get("i_torikeshi_status")); // 2:全取消
        assertEquals(8, result.get("i_torikeshi_suryo")); // 注文数
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }
    
    // === 受注取消 正常系ケース3: 部分取消が結果的に全取消になる ===
    // 解説: 部分取消としてリクエストするが、取消数量が注文数と一致するため、システムが自動的に全取消として処理することを確認する。
    //       TR_SP_CHUMONテーブルの取消ステータスが「2:全取消」になることを検証する。
    @Test
    @DisplayName("正常系: 受注取消（部分取消が結果的に全取消になる）")
    void testCancelOrder_PartialToFull_Success() throws Exception {
        String nohinkahiJohoId = "CHUMON009";
        int torikeshiSu = 7; // 注文数と同数

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, String.valueOf(torikeshiSu), 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk());

        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?", nohinkahiJohoId);
        assertEquals("2", result.get("i_torikeshi_status")); // 2:全取消
        assertEquals(torikeshiSu, result.get("i_torikeshi_suryo"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 受注取消 正常系ケース4: 伝票番号を含むリクエストでの部分取消 ===
    // 解説: nohinkahi_joho_idをキーとして取消を行いつつ、リクエストに伝票番号が含まれる場合のチェック（cancel_checkID）が正常に通過することを確認する。
    //       APIが正常終了し、関連するTR_SP_CHUMONテーブルが正しく更新されることを確認する。
    @Test
    @DisplayName("正常系: 受注取消（伝票番号指定・部分取消）")
    void testCancelOrder_Partial_Success_WithDpyNo() throws Exception {
        int torikeshiSu = 5;
        // この伝票キーは I_NOHINKAHI_JOHO_ID = 'CHUMON005' に紐づく
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", "CHUMON005", 1, String.valueOf(torikeshiSu), 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        // DB検証
        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?", "CHUMON005");
        assertEquals("1", result.get("i_torikeshi_status")); // 1:部分取消
        assertEquals(torikeshiSu, result.get("i_torikeshi_suryo"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 受注取消 異常系ケース1: キー未指定エラー ===
    // 解説: 受注取消時に、識別キーである nohinkahi_joho_id と dpy_no の両方を指定せずにリクエストを送信する。
    //       内部エラーコード「4001」(受注取消不可のデータ)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（キー未指定エラー）- 4001")
    void testCancelOrder_Error_NoKeys() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, null, 1, "1", 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4001")));
    }

    // === 受注取消 異常系ケース2: 取消不可エラー ===
    // 解説: 仕様上、取消が許可されないデータ（患者ID未入力の販売実績データ）に対して受注取消を試み、
    //       内部エラーコード「4001」(受注取消不可のデータ)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（取消不可エラー: 患者IDなし）")
    void testCancelOrder_Error_CannotCancel() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B04", "K04", "N04", "L04", "20251004", "20251005", null, 1, null, 1, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4001")));
    }

    // === 受注取消 異常系ケース3: 数量超過エラー ===
    // 解説: 注文数を超える数量で受注取消を試み、内部エラーコード「4002」(受注取消数量が注文数を超過)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（数量超過エラー）- 4002")
    void testCancelOrder_Error_QuantityExceeded() throws Exception {
        String nohinkahiJohoId = "CHUMON003"; // 注文数: 5

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, "6", 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4002")));
    }

    // === 受注取消 異常系ケース4: 不正な数量エラー（0） ===
    // 解説: 受注取消数量に1未満の整数(0)を指定し、内部エラーコード「4003」(受注取消数量が1以上の整数でない)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（数量不正エラー: 0）- 4003")
    void testCancelOrder_Error_InvalidQuantity_Zero() throws Exception {
        String nohinkahiJohoId = "CHUMON001"; // 既存のデータを使用

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, "0", 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4003")));
    }

    // === 受注取消 異常系ケース5: DB更新失敗エラー ===
    // 解説: @SpyBeanを利用してMapperの振る舞いをモック化し、DB更新処理(cancelOrder)が0件を返却する状況を意図的に再現する。
    //       サービスがこれを検知し、システムエラーをスローすることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（DB更新失敗）- SystemError")
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void testCancelOrder_Error_UpdateFailure() throws Exception {
        String nohinkahiJohoId = "CHUMON001";
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, "1", 0, null, 0, null);

        // MapperのcancelOrderメソッドが0を返すように振る舞いを上書き
        doReturn(0).when(cancelReturnOrderMapper).cancelOrder(any(CancelReturnOrderRequestParameter.class));

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }

    // === 受注取消 異常系ケース6: 不正な数量エラー（文字列） ===
    // 解説: 受注取消数量に数値以外の文字列を指定し、バリデーションエラーが返却されることを確認する。
    //       Bean Validationの@Patternに違反するため、内部エラーコード「400」が返却されることを確認する。
    @Test
    @DisplayName("異常系: 受注取消（数量不正エラー: 文字列）- 400")
    void testCancelOrder_Error_InvalidQuantity_NotANumber() throws Exception {
        String nohinkahiJohoId = "CHUMON001";

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, nohinkahiJohoId, 1, "a", 0, null, 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("400")));
    }

    // ====================================================================================================
    // 返品 (sousa_kbn = 2)
    // ====================================================================================================

    // === 返品 正常系ケース1: 部分返品 ===
    // 解説: 販売実績の一部を返品する。
    //       APIが正常終了(200 OK)し、TR_SP_HANBAI_JISSEKI_INFテーブルの返品ステータスが「1:部分返品」になり、
    //       指定した返品数量が記録されることを確認する。
    @Test
    @DisplayName("正常系: 返品（部分返品）")
    void testReturnOrder_Partial_Success() throws Exception {
        int henpinSuryo = 5;

        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", null, 2, null, 0, String.valueOf(henpinSuryo), 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_DPY_BNO = ?", "B05");
        assertEquals("1", result.get("i_sp_henpin_status")); // 1:部分返品
        assertEquals(henpinSuryo, result.get("i_sp_henpin_suryo"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 返品 正常系ケース2: 全返品 ===
    // 解説: 販売実績の全てを返品する（全返品フラグを使用）。
    //       APIが正常終了(200 OK)し、TR_SP_HANBAI_JISSEKI_INFテーブルの返品ステータスが「2:全返品」になり、
    //       返品数量が元の販売数と同じになることを確認する。
    @Test
    @DisplayName("正常系: 返品（全返品）")
    void testReturnOrder_Full_Success() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B06", "K06", "N06", "L06", "20251006", "20251007", null, 2, null, 0, null, 1, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_DPY_BNO = ?", "B06");
        assertEquals("2", result.get("i_sp_henpin_status")); // 2:全返品
        assertEquals(15, result.get("i_sp_henpin_suryo")); // 販売数
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 返品 正常系ケース3: 部分返品が結果的に全返品になる ===
    // 解説: 部分返品としてリクエストするが、返品数量が販売数と一致するため、システムが自動的に全返品として処理することを確認する。
    //       TR_SP_HANBAI_JISSEKI_INFテーブルの返品ステータスが「2:全返品」になることを検証する。
    @Test
    @DisplayName("正常系: 返品（部分返品が結果的に全返品になる）")
    void testReturnOrder_PartialToFull_Success() throws Exception {
        // 販売数: 20
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", null, 2, null, 0, "20", 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_DPY_BNO = ?", "B05");
        assertEquals("2", result.get("i_sp_henpin_status")); // 2:全返品
        assertEquals(20, result.get("i_sp_henpin_suryo"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 返品 正常系ケース4: nohinkahi_joho_idを含むリクエストでの部分返品 ===
    // 解説: 伝票番号をキーとして返品しつつ、リクエストに nohinkahi_joho_id が含まれる場合のチェック（return_checkKekka）が正常に通過することを確認する。
    //       APIが正常終了し、関連するTR_SP_HANBAI_JISSEKI_INFテーブルが正しく更新されることを確認する。
    @Test
    @DisplayName("正常系: 返品（nohinkahi_joho_id指定・部分返品）")
    void testReturnOrder_Partial_Success_WithNohinkahiJohoId() throws Exception {
        int henpinSuryo = 5;
        // このIDは伝票キー 'B05' に紐づく
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", "CHUMON005", 2, null, 0, String.valueOf(henpinSuryo), 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));

        // DB検証
        Map<String, Object> result = jdbcTemplate.queryForMap("SELECT * FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_NOHINKAHI_JOHO_ID = ?", "CHUMON005");
        assertEquals("1", result.get("i_sp_henpin_status")); // 1:部分返品
        assertEquals(henpinSuryo, result.get("i_sp_henpin_suryo"));
        assertEquals("test-user", result.get("i_ksn_id"));
        assertNotNull(result.get("i_ksn_ymd"));
    }

    // === 返品 異常系ケース1: キー未指定エラー ===
    // 解説: 返品時に、識別キーである nohinkahi_joho_id と dpy_no の両方を指定せずにリクエストを送信する。
    //       内部エラーコード「4004」(返品不可のデータ)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 返品（キー未指定エラー）- 4004")
    void testReturnOrder_Error_NoKeys() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, null, 2, null, 0, "1", 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4004")));
    }

    // === 返品 異常系ケース2: 返品不可エラー ===
    // 解説: 返品対象となる販売実績が存在しない納品可否判断IDを指定して返品を試み、
    //       内部エラーコード「4004」(返品不可のデータ)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 返品（返品不可エラー: 販売実績なし）")
    void testReturnOrder_Error_CannotReturn() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter(null, null, null, null, null, null, "CHUMON008", 2, null, 0, null, 1, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4004")));
    }

    // === 返品 異常系ケース3: 数量超過エラー ===
    // 解説: 販売数を超える数量で返品を試み、内部エラーコード「4005」(返品数量が販売数を超過)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 返品（数量超過エラー）- 4005")
    void testReturnOrder_Error_QuantityExceeded() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B07", "K07", "N07", "L07", "20251007", "20251008", null, 2, null, 0, "9", 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4005")));
    }
    
    // === 返品 異常系ケース4: 不正な数量エラー（0） ===
    // 解説: 返品数量に1未満の整数(0)を指定し、内部エラーコード「4006」(返品数量が1以上の整数でない)が返却されることを確認する。
    @Test
    @DisplayName("異常系: 返品（数量不正エラー: 0）- 4006")
    void testReturnOrder_Error_InvalidQuantity_Zero() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", null, 2, null, 0, "0", 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4006")));
    }

    // === 返品 異常系ケース5: DB更新失敗エラー ===
    // 解説: @SpyBeanを利用してMapperの振る舞いをモック化し、DB更新処理(returnOrder)が0件を返却する状況を意図的に再現する。
    //       サービスがこれを検知し、システムエラーをスローすることを確認する。
    @Test
    @DisplayName("異常系: 返品（DB更新失敗）- SystemError")
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void testReturnOrder_Error_UpdateFailure() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B06", "K06", "N06", "L06", "20251006", "20251007", null, 2, null, 0, null, 1, null);

        // MapperのreturnOrderメソッドが0を返すように振る舞いを上書き
        doReturn(0).when(cancelReturnOrderMapper).returnOrder(any(CancelReturnOrderRequestParameter.class));

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }
    
    // === 返品 異常系ケース6: 不正な数量エラー（文字列） ===
    // 解説: 返品数量に数値以外の文字列を指定し、バリデーションエラーが返却されることを確認する。
    //       Bean Validationの@Patternに違反するため、内部エラーコード「400」が返却されることを確認する。
    @Test
    @DisplayName("異常系: 返品（数量不正エラー: 文字列）- 400")
    void testReturnOrder_Error_InvalidQuantity_NotANumber() throws Exception {
        CancelReturnOrderRequestParameter param = new CancelReturnOrderRequestParameter("B05", "K05", "N05", "L05", "20251005", "20251006", null, 2, null, 0, "a", 0, null);

        mockMvc.perform(post("/api/order_cancel_return")
                        .cookie(new Cookie("AuthToken", token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("400")));
    }

}