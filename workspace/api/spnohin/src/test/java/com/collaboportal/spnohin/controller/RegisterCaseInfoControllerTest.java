package com.collaboportal.spnohin.controller;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.Cookie;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.collaboportal.spnohin.repository.CommonUpdateCaseMapper;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.mockito.Mockito;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.test.mock.mockito.SpyBean;
import static org.mockito.Mockito.doReturn;

/**
 * {@link com.collaboportal.spnohin.controller.RegisterCaseInfoController} のテストクラス。
 * 症例情報新規登録APIの各種シナリオを検証します。
 */
@Transactional
@Sql("/sql/RegisterCaseInfoControllerTest.sql")
class RegisterCaseInfoControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private CommonUpdateCaseMapper commonUpdateCaseMapper;

    private final String TEST_USER_ID = "testuser";
    private final String SUCCESS_ID = "B9B7F65F-A53D-5454-9B32-A43A67B4B651";
    private final String ALREADY_REGISTERED_ID = "C0C8A76A-B64E-6565-AC43-B54B78C5C762";
    private final String SALES_NOT_FOUND_ID = "D1D9B87B-C75F-7676-BD54-C65C89D6D873";
    private final String MINIMAL_PARAM_ID = "E2E0C98C-D860-8787-CE65-D76D90E7E984";
    private final String TEST_KNJID = "KNJ001";
    private final String TEST_KKKID = "1001";

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken(TEST_USER_ID, 3, TEST_KKKID);
    }
    
    @AfterEach
    void tearDown() {
        Mockito.reset(commonUpdateCaseMapper);
    }

    private CommonUpdateCaseRequestParameter createBaseParam() {
        CommonUpdateCaseRequestParameter param = new CommonUpdateCaseRequestParameter();
        param.setNohinkahi_joho_id(SUCCESS_ID);
        param.setKnjjh_id(TEST_KNJID);
        param.setKkk_id(TEST_KKKID);
        param.setToyo_ymd("20251015");
        param.setToyo_ymd_flg("0");
        param.setShoho_ymd("20251014");
        param.setShoho_ymd_flg("0");
        param.setToyo_cnt("2"); // 過去最大(1)+1
        param.setToyo_cnt_flg("0");
        param.setToyo_amt("50");
        param.setShoho_days("30");
        param.setNext_toyo_ymd("20251115");
        param.setNext_toyo_ymd_flg("0");
        param.setMr_rnrk_zku("MRへの連絡事項（登録）");
        param.setBiko_1("備考1");
        param.setBiko_2("備考2");
        param.setBiko_3("備考3");
        param.setBiko_4("備考4");
        param.setBiko_5("備考5");
        return param;
    }

    // =================================================================================================
    // 正常系テスト (Success Scenarios)
    // =================================================================================================

    /**
     * 正常系: 全てのパラメータが有効な場合の症例情報新規登録。
     * <p>
     * 条件: 全ての入力項目に正常値を設定する。
     * 期待結果: HTTPステータス200、内部エラーコード"200"が返却される。
     *          DBに症例情報が正しく登録され、販売実績情報が更新される。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_Success() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // --- DB状態の検証 ---
        // 症例情報(TR_SP_HIS)の登録内容を確認
        String hisSql = "SELECT I_TOYO_YMD, I_FUME_STATUS, I_USER_ID FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Map<String, Object> hisResult = jdbcTemplate.queryForMap(hisSql, SUCCESS_ID);
        assertEquals("20251015", hisResult.get("I_TOYO_YMD"));
        assertEquals(0, ((Number) hisResult.get("I_FUME_STATUS")).intValue());
        assertEquals(TEST_USER_ID, hisResult.get("I_USER_ID"));

        // 販売実績(TR_SP_HANBAI_JISSEKI_INF)の更新内容を確認
        String salesSql = "SELECT I_EMAIL_SEND_STATUS_2 FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_NOHINKAHI_JOHO_ID = ?";
        String updatedStatus = jdbcTemplate.queryForObject(salesSql, String.class, SUCCESS_ID);
        assertEquals("3", updatedStatus); // 症例入力メール送信フラグが'3'(入力完了)に更新されること
    }

    /**
     * 正常系: 必須項目のみで症例情報を新規登録。
     * <p>
     * 条件: 必須項目（納品可否情報ID、患者情報ID、企画ID）のみ設定する。
     * 期待結果: HTTPステータス200、内部エラーコード"200"が返却される。
     *          DBに症例情報が正しく登録される。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_Success_WithRequiredParamsOnly() throws Exception {
        CommonUpdateCaseRequestParameter param = new CommonUpdateCaseRequestParameter();
        param.setNohinkahi_joho_id(MINIMAL_PARAM_ID);
        param.setKnjjh_id("KNJ004");
        param.setKkk_id("1004");

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", generateToken(TEST_USER_ID, 3, "1004")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // --- DB状態の検証 ---
        String hisSql = "SELECT COUNT(*) FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Integer count = jdbcTemplate.queryForObject(hisSql, Integer.class, MINIMAL_PARAM_ID);
        assertEquals(1, count);

        String salesSql = "SELECT I_EMAIL_SEND_STATUS_2 FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_NOHINKAHI_JOHO_ID = ?";
        String updatedStatus = jdbcTemplate.queryForObject(salesSql, String.class, MINIMAL_PARAM_ID);
        assertEquals("3", updatedStatus);
    }

    /**
     * 正常系: 全ての不明フラグが '1' の場合の症例情報登録。
     * <p>
     * 条件: 全ての不明フラグを'1'に設定する。
     * 期待結果: 入力チェックがスキップされ、正常に登録が完了する。
     *          DBの不明区分が全てのフラグを合算した値(15)で登録される。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_Success_WithAllFumeiFlags() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setToyo_ymd_flg("1");
        param.setShoho_ymd_flg("1");
        param.setToyo_cnt_flg("1");
        param.setNext_toyo_ymd_flg("1");
        param.setToyo_ymd(null);
        param.setShoho_ymd(null);
        param.setToyo_cnt(null);
        param.setNext_toyo_ymd(null);

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // 不明区分の計算結果を検証: 1(投与日) + 2(処方日) + 4(回数) + 8(次回予定日) = 15
        String hisSql = "SELECT I_FUME_STATUS FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Integer fumeiKbn = jdbcTemplate.queryForObject(hisSql, Integer.class, SUCCESS_ID);
        assertEquals(15, fumeiKbn);
    }

    // =================================================================================================
    // 異常系テスト (Error Scenarios)
    // =================================================================================================

    /**
     * 異常系: 必須パラメータが欠損している場合にバリデーションエラーが発生すること。
     */
    @Test
    void testRegisterCaseInfo_ValidationError_Required() throws Exception {
        String token = generateToken(TEST_USER_ID, 0, TEST_KKKID);
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(null);

        mockMvc.perform(post("/api/caseInfo_register").cookie(new Cookie("AuthToken", token)).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()))));
    }

    /**
     * 正常系: 投与(処方)回数が不正な値でも登録できること。
     * <p>
     * 条件: 投与回数に、過去の最大投与回数+2の値を設定する。
     * 期待結果: HTTPステータス200、内部エラーコードが"200"となる。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_InputCheckError_ToyoCnt() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setToyo_cnt("3"); // 過去の最大(1)+2はエラー

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));
    }

    /**
     * 異常系: 次回投与(処方)予定日が処方日より過去の場合にエラーが発生すること。
     * <p>
     * 条件: 次回投与予定日に、処方日より前の日付を設定する。
     * 期待結果: HTTPステータス200、内部エラーコードがNEXT_TOYO_YMD_INVALID_ERROR(4003)となる。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_InputCheckError_NextToyoYmd() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNext_toyo_ymd("20251013"); // 処方日(10/14)より前の日付

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.NEXT_TOYO_YMD_INVALID_ERROR.getInternalErrorCode()))));
    }

    /**
     * 異常系: 既に登録済みの症例情報を再度登録しようとした場合にシステムエラーが発生すること。
     * <p>
     * 条件: DBのTR_SP_HISテーブルに既に存在するIDを指定する。
     * 期待結果: 一意制約違反が検知され、HTTPステータス200、内部エラーコードがSYSTEM_ERROR(500)となる。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_AlreadyRegistered() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(ALREADY_REGISTERED_ID);
        param.setKnjjh_id("KNJ002");
        param.setKkk_id("1002");

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", generateToken(TEST_USER_ID, 3, "1002")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()))));
    }

    /**
     * 異常系: 更新対象の販売実績情報(TR_SP_HANBAI_JISSEKI_INF)が存在しない場合にシステムエラーが発生すること。
     * <p>
     * 条件: DBのTR_SP_HANBAI_JISSEKI_INFテーブルに存在しないIDを指定する。
     * 期待結果: 0件更新となり、HTTPステータス200、内部エラーコードがSYSTEM_ERROR(500)となる。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_SalesRecordNotFound() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(SALES_NOT_FOUND_ID);
        param.setKnjjh_id("KNJ003");
        param.setKkk_id("1003");

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", generateToken(TEST_USER_ID, 3, "1003")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()))));
    }

    /**
     * 異常系: commonUpdateCaseMapper.registerCaseInfo が 0 を返した場合にシステムエラーが発生することの検証。
     * <p>
     * 条件: commonUpdateCaseMapper.registerCaseInfo が 0 を返すように設定する。
     * 期待結果: HTTPステータス200、内部エラーコードがSYSTEM_ERROR(500)となる。
     * </p>
     */
    @Test
    void testRegisterCaseInfo_ThrowsSystemError_WhenMapperReturnsZero() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();

        // commonUpdateCaseMapper.registerCaseInfo が 0 を返すようにスパイを設定
        doReturn(0).when(commonUpdateCaseMapper).registerCaseInfo(any(CommonUpdateCaseRequestParameter.class));

        mockMvc.perform(post("/api/caseInfo_register")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()))));
    }
}
