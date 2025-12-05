package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.test.BaseControllerTest;
import jakarta.servlet.http.Cookie;
import com.collaboportal.spnohin.repository.RegisterShoreKanriStatusListPatientIDMapper;
import com.collaboportal.spnohin.model.RegisterShoreKanriStatusListPatientIDRequestParameter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.HttpStatus;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;


import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doReturn;
import static org.hamcrest.Matchers.is;

/**
 * <h1>患者ID登録API (RegisterShoreKanriStatusListPatientIDController) のテストクラス</h1>
 *
 * <h2>テストの構成方針</h2>
 * <ul>
 *     <li>
 *         <b>テストの意図の明確化:</b>
 *         {@link DisplayName}には、「【分類】【観点】条件 → 期待結果」の形式で、各テストの目的を具体的に記述しています。
 *     </li>
 *     <li>
 *         <b>テストデータ:</b>
 *         テストデータは {@code RegisterShoreKanriStatusListPatientIDControllerTest.sql} に集約し、
 *         各テストケースに対応するデータセットを準備しています。
 *     </li>
 * </ul>
 */
@Transactional
@Sql("/sql/RegisterShoreKanriStatusListPatientIDControllerTest.sql")
public class RegisterShoreKanriStatusListPatientIDControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private RegisterShoreKanriStatusListPatientIDMapper mapper;

    private static final String TARGET_URL = "/api/shoreKanriStatusList_patientID_register";

    private String userToken;

    @BeforeEach
    public void setUp() {
        this.userToken = generateToken("test-user", 3, "12345");
    }

    // =================================================================================================
    // 正常系テスト
    // =================================================================================================

    @Test
    @DisplayName("【正常系】必須項目を全て設定し登録 → 正常に処理が完了しDBが正しく更新される")
    public void test01_Success_AllParams() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B01",
                "dpy_kno_gb": "K01",
                "dpy_no": "D000001",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "a3c4a952-268d-446c-88d8-2e5a35b8258c"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200"))); // 正常終了コード200を確認

        // --- DB更新結果の検証 ---

        // 1. TR_SP_CHUMON テーブルの検証
        Map<String, Object> chumonRecord = jdbcTemplate.queryForMap(
            "SELECT * FROM sp_nohin.TR_SP_CHUMON WHERE I_NOHINKAHI_JOHO_ID = ?", "a3c4a952-268d-446c-88d8-2e5a35b8258c");
        
        assertEquals("1", chumonRecord.get("I_SP_HANBAIJISSEKI_HIMODUKE_STATUS"), "注文情報の紐付けステータスが'1'に更新されていること");
        assertEquals("test-user", chumonRecord.get("I_KSN_ID"), "注文情報の更新者IDが正しく設定されていること");
        assertNotNull(chumonRecord.get("I_KSN_YMD"), "注文情報の更新日時が設定されていること");

        // 2. TR_SP_HANBAI_JISSEKI_INF テーブルの検証
        Map<String, Object> hanbaiRecord = jdbcTemplate.queryForMap(
            "SELECT * FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_DPY_BNO = 'B01' AND I_DPY_NO = 'D000001'");

        assertEquals("a3c4a952-268d-446c-88d8-2e5a35b8258c", hanbaiRecord.get("I_NOHINKAHI_JOHO_ID").toString().toLowerCase(), "販売実績に注文情報のIDが紐付けられていること");
        assertEquals("3", hanbaiRecord.get("I_EMAIL_SEND_STATUS_1"), "販売実績のメール送信ステータスが'3'に更新されていること");
        assertEquals("20251102", hanbaiRecord.get("I_SHOREJOHO_INPUT_LIMIT_YMD"), "販売実績の症例情報入力期限日が正しく設定されていること");
        assertEquals("test-user", hanbaiRecord.get("I_KSN_ID"), "販売実績の更新者IDが正しく設定されていること");
        assertNotNull(hanbaiRecord.get("I_KSN_YMD"), "販売実績の更新日時が設定されていること");
    }

    // =================================================================================================
    // 異常系テスト
    // =================================================================================================

    @Test
    @DisplayName("【異常系】【バリデーション】必須項目(nohinkahi_joho_id)がnull → 400 Bad Request")
    public void test11_ValidationError_MissingNohinkahiJohoId() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B01",
                "dpy_kno_gb": "K01",
                "dpy_no": "D000001",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": null
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }
    
    @Test
    @DisplayName("【異常系】【データ整合性】存在しない納品可否情報IDを指定 → 500 Internal Server Error")
    public void test12_DataError_NohinkahiJohoIdNotFound() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B01",
                "dpy_kno_gb": "K01",
                "dpy_no": "D000001",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "00000000-0000-0000-0000-000000000000"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }

    @Test
    @DisplayName("【異常系】【データ整合性】販売実績と納品可否情報の得意先コードが不一致 → 500 Internal Server Error")
    public void test13_DataError_TokCodMismatch() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B02",
                "dpy_kno_gb": "K02",
                "dpy_no": "D000002",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "b3c4a952-268d-446c-88d8-2e5a35b8258d"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }

    @Test
    @DisplayName("【正常系】【データ整合性】対象の納品可否情報が既に紐付け済み → 200 OK")
    public void test14_DataError_AlreadyLinked() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B03",
                "dpy_kno_gb": "K03",
                "dpy_no": "D000003",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "c3c4a952-268d-446c-88d8-2e5a35b8258e"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))));
    }

    @Test
    @DisplayName("【異常系】【データ整合性】対象の販売実績が存在しない → 404 Not Found")
    public void test16_DataError_SalesRecordNotFound() throws Exception {
        String requestBody = """
            {
                "dpy_bno": "B99",
                "dpy_kno_gb": "K99",
                "dpy_no": "D999999",
                "dpy_lno": "99",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "a3c4a952-268d-446c-88d8-2e5a35b8258c"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    @Test
    @DisplayName("【異常系】【更新0件】納品可否判断情報の更新件数が0件 → 500 Internal Server Error")
    public void test21_UpdateError_NohinkahiUpdateReturnsZero() throws Exception {
        Mockito.reset(mapper);
        // updateNohinkahi が0を返すようにモック化
        doReturn(0).when(mapper).updateNohinkahi(anyString(), anyString(), anyString(), anyString());

        String requestBody = """
            {
                "dpy_bno": "B01",
                "dpy_kno_gb": "K01",
                "dpy_no": "D000001",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "a3c4a952-268d-446c-88d8-2e5a35b8258c"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }

    @Test
    @DisplayName("【異常系】【更新0件】販売実績の更新件数が0件 → 500 Internal Server Error")
    public void test22_UpdateError_SalesUpdateReturnsZero() throws Exception {
        Mockito.reset(mapper);
        // updateSales が0を返すようにモック化。any()の代わりにargThatで型を指定する
        doReturn(1).when(mapper).updateNohinkahi(anyString(), anyString(), anyString(), anyString());
        doReturn(0).when(mapper).updateSales(argThat(param -> param instanceof RegisterShoreKanriStatusListPatientIDRequestParameter));

        String requestBody = """
            {
                "dpy_bno": "B01",
                "dpy_kno_gb": "K01",
                "dpy_no": "D000001",
                "dpy_lno": "01",
                "dpy_ymd": "20251023",
                "dpy_uriage_ymd": "20251023",
                "nohinkahi_joho_id": "a3c4a952-268d-446c-88d8-2e5a35b8258c"
            }
            """;

        mockMvc.perform(post(TARGET_URL)
                        .cookie(new Cookie("AuthToken", userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))));
    }
}