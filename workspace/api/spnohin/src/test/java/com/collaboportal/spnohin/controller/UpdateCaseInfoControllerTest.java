package com.collaboportal.spnohin.controller;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link com.collaboportal.spnohin.controller.UpdateCaseInfoController} のテストクラス。
 * 症例情報更新APIの各種シナリオを検証します。
 */
@Transactional
@Sql("/sql/UpdateCaseInfoControllerTest.sql")
class UpdateCaseInfoControllerTest extends BaseControllerTest {

    /** Spring MVCの動作を模倣するためのモックオブジェクト */
    @Autowired
    private MockMvc mockMvc;

    /** JavaオブジェクトとJSONを相互変換するためのマッパー */
    @Autowired
    private ObjectMapper objectMapper;

    /** テスト用のSQL実行やDB状態検証のためのテンプレート */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** テストで使用する共通のユーザーID */
    private final String TEST_USER_ID = "testuser";
    /** 正常系テストで使用する納品可否判断情報内部ID */
    private final String SUCCESS_ID = "816142D1-169E-4314-8773-144209422175";
    /** 症例情報(HIS)が見つからない異常系テスト用のID */
    private final String HIS_NOT_FOUND_ID = "D5B5B6F1-8DD9-4B7F-8C64-4B5B6F1E8DD9";
    /** 販売実績が見つからない異常系テスト用のID */
    private final String SALES_NOT_FOUND_ID = "F0C6C7D2-9EEA-5C8A-1D75-5C6C7D2F9EAB";
    /** エヴキーザ企画・必須項目のみテスト用のID */
    private final String EVKEEZA_SUCCESS_ID = "E4A60054-158B-4C60-899A-B025AF4A4044";
    /** テストで使用する共通の患者ID */
    private final String TEST_KNJID = "KNJ001";
    /** テストで使用する共通の企画ID */
    private final String TEST_KKKID = "1001";

    /**
     * テスト用のリクエストパラメータのベースを生成します。
     * 全てのパラメータに正常値を設定した状態のインスタンスを返します。
     * @return CommonUpdateCaseRequestParameterのインスタンス
     */
    private CommonUpdateCaseRequestParameter createBaseParam() {
        CommonUpdateCaseRequestParameter param = new CommonUpdateCaseRequestParameter();
        param.setNohinkahi_joho_id(SUCCESS_ID);
        param.setKnjjh_id(TEST_KNJID);
        param.setKkk_id(TEST_KKKID);
        param.setToyo_ymd("20251015");
        param.setToyo_ymd_flg("0");
        param.setShoho_ymd("20251014");
        param.setShoho_ymd_flg("0");
        param.setToyo_cnt("2"); // SQLで設定した過去の最大投与回数(1) + 1
        param.setToyo_cnt_flg("0");
        param.setToyo_amt("50");
        param.setShoho_days("30");
        param.setNext_toyo_ymd("20251115");
        param.setNext_toyo_ymd_flg("0");
        param.setMr_rnrk_zku("MRへの連絡事項（更新）");
        param.setBiko_1("備考1");
        param.setBiko_2("備考2");
        param.setBiko_3("備考3");
        param.setBiko_4("備考4");
        param.setBiko_5("備考5");
        return param;
    }

    private String token;

    @BeforeEach
    void setUp() {
        token = generateToken(TEST_USER_ID, 3, TEST_KKKID);
    }

    // =================================================================================================
    // 正常系テスト (Success Scenarios)
    // =================================================================================================

    /**
     * 正常系: 全てのパラメータが有効な場合の症例情報更新。
     * <p>
     * 条件: 全ての入力項目に正常値を設定する。
     * 期待結果: HTTPステータス200、内部エラーコード"200"が返却される。
     *          DBの症例情報と販売実績情報が正しく更新される。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // --- DB状態の検証 ---
        // 症例情報(TR_SP_HIS)の更新内容を確認
        String hisSql = "SELECT * FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Map<String, Object> hisResult = jdbcTemplate.queryForMap(hisSql, SUCCESS_ID);
        assertEquals("20251015", hisResult.get("I_TOYO_YMD"));
        assertEquals("20251014", hisResult.get("I_SHOHO_YMD"));
        assertEquals(2, ((Number) hisResult.get("I_TOYO_COUNT")).intValue());
        assertEquals(50, ((Number) hisResult.get("I_TOYO_VIAL_COUNT")).intValue());
        assertEquals(30, ((Number) hisResult.get("I_SHOHO_DAYS")).intValue());
        assertEquals("20251115", hisResult.get("I_NEXT_TOYO_YMD"));
        assertEquals(0, ((Number) hisResult.get("I_FUME_STATUS")).intValue()); // 不明フラグなし(0)であること
        assertEquals("MRへの連絡事項（更新）", hisResult.get("I_MR_RNRK_ZKU"));
        assertEquals("備考1", hisResult.get("I_BIKO_1"));
        assertEquals("備考2", hisResult.get("I_BIKO_2"));
        assertEquals("備考3", hisResult.get("I_BIKO_3"));
        assertEquals("備考4", hisResult.get("I_BIKO_4"));
        assertEquals("備考5", hisResult.get("I_BIKO_5"));

        // 販売実績(TR_SP_HANBAI_JISSEKI_INF)の更新内容を確認
        String salesSql = "SELECT I_EMAIL_SEND_STATUS_2, I_SHORE_NYURYOKU_STATUS FROM sp_nohin.TR_SP_HANBAI_JISSEKI_INF WHERE I_NOHINKAHI_JOHO_ID = ?";
        Map<String, Object> salesResult = jdbcTemplate.queryForMap(salesSql, SUCCESS_ID);
        assertEquals("3", salesResult.get("I_EMAIL_SEND_STATUS_2")); // 症例入力メール送信フラグが'3'(入力完了)に更新されること
    }

    /**
     * 正常系: 全ての不明フラグが '1' の場合の症例情報更新。
     * <p>
     * 条件: 全ての不明フラグを'1'に設定する。
     * 期待結果: 入力チェックがスキップされ、正常に更新が完了する。
     *          DBの不明区分が全てのフラグを合算した値(15)で更新される。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success_WithAllFumeiFlags() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setToyo_ymd_flg("1");
        param.setShoho_ymd_flg("1");
        param.setToyo_cnt_flg("1");
        param.setNext_toyo_ymd_flg("1");

        mockMvc.perform(post("/api/caseInfo_update")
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
    
    /**
     * 正常系: 不明フラグが混在している場合の症例情報更新。
     * <p>
     * 条件: 投与日不明フラグと処方日不明フラグのみ'1'に設定する。
     * 期待結果: 正常に更新が完了し、DBの不明区分が対象フラグを合算した値(3)で更新される。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success_WithMixedFumeiFlags() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        // 投与日と処方日を不明に設定
        param.setToyo_ymd_flg("1");
        param.setShoho_ymd_flg("1");

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // 不明区分の計算結果を検証: 1(投与日) + 2(処方日) = 3
        String hisSql = "SELECT I_FUME_STATUS FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Integer fumeiKbn = jdbcTemplate.queryForObject(hisSql, Integer.class, SUCCESS_ID);
        assertEquals(3, fumeiKbn);
    }

    /**
     * 正常系: 不明フラグにより入力チェックがスキップされることの検証。
     * <p>
     * 条件: 処方日不明フラグ、または次回投与予定日不明フラグが'1'の場合。
     * 期待結果: 次回投与予定日が処方日より過去でも、エラーにならずに更新が成功する。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success_CheckSkippedByFlags() throws Exception {
        // ケース1: 処方日不明フラグが'1'のため、次回投与予定日チェックがスキップされる
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setShoho_ymd_flg("1");
        param.setShoho_ymd(null);
        param.setNext_toyo_ymd("20200101"); // 本来ならエラーだが、処方日不明なのでチェックされない

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // ケース2: 次回投与予定日不明フラグが'1'のため、次回投与予定日チェックがスキップされる
        param = createBaseParam();
        param.setNext_toyo_ymd_flg("1");
        param.setNext_toyo_ymd(null);

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));
    }

    /**
     * 正常系: 関連項目がnullのため入力チェックがスキップされることの検証。
     * <p>
     * 条件: 処方日、または次回投与予定日がnullの場合。
     * 期待結果: 次回投与予定日チェックのロジックが実行されず、更新が成功する。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success_CheckSkippedByNull() throws Exception {
        // ケース1: 処方日がnullのため、次回投与予定日チェックがスキップされる
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setShoho_ymd(null);
        param.setNext_toyo_ymd("20200101"); // 本来ならエラーだが、処方日nullなのでチェックされない

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // ケース2: 次回投与予定日がnullのため、次回投与予定日チェックがスキップされる
        param = createBaseParam();
        param.setNext_toyo_ymd(null);

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));
    }

    /**
     * 正常系: エヴキーザ企画の必須項目のみで症例情報を更新する。
     * <p>
     * 条件: 処方日、投与量、処方日数、MR連絡、備考などをNULLで送信する。
     * 期待結果: 正常に更新が完了し、HTTPステータス200、内部エラーコード"200"が返却される。
     *          DBの該当項目がNULLで更新される。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_Success_EvkeezaRequiredFields() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(EVKEEZA_SUCCESS_ID);
        // KNJIDとKKKIDはテストデータに合わせて変更
        param.setKnjjh_id("KNJ004");
        param.setKkk_id("1004");

        // レビュー指摘に基づき、一部の項目をNULLに設定
        param.setShoho_ymd(null);
        param.setShoho_ymd_flg(null); // 指摘通りNULLを設定
        param.setToyo_amt(null);
        param.setShoho_days(null);
        param.setMr_rnrk_zku(null);
        param.setBiko_1(null);
        param.setBiko_2(null);
        param.setBiko_3(null);
        param.setBiko_4(null);
        param.setBiko_5(null);

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", generateToken(TEST_USER_ID, 3, "1004")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")));

        // --- DB状態の検証 ---
        String hisSql = "SELECT * FROM sp_nohin.TR_SP_HIS WHERE I_NOHINKAHI_JOHO_ID = ?";
        Map<String, Object> hisResult = jdbcTemplate.queryForMap(hisSql, EVKEEZA_SUCCESS_ID);

        // 更新された項目
        assertEquals("20251015", hisResult.get("I_TOYO_YMD"));
        assertEquals(2, ((Number) hisResult.get("I_TOYO_COUNT")).intValue());
        assertEquals("20251115", hisResult.get("I_NEXT_TOYO_YMD"));

        // NULLに設定された項目
        assertNull(hisResult.get("I_SHOHO_YMD"));
        assertNull(hisResult.get("I_TOYO_VIAL_COUNT"));
        assertNull(hisResult.get("I_SHOHO_DAYS"));
        assertNull(hisResult.get("I_MR_RNRK_ZKU"));
        assertNull(hisResult.get("I_BIKO_1"));
        assertNull(hisResult.get("I_BIKO_5"));
    }

    // =================================================================================================
    // 異常系テスト (Error Scenarios)
    // =================================================================================================

    /**
     * 異常系: 必須パラメータが欠損している場合にバリデーションエラーが発生すること。
     * <p>
     * 条件: 必須項目である nohinkahi_joho_id, knjjh_id, kkk_id のいずれかがnullまたは空文字。
     * 期待結果: HTTPステータス200、内部エラーコードがVALIDATION_ERROR(400)となる。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_ValidationError_Required() throws Exception {
        // ケース1: nohinkahi_joho_id が null
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(null);
        mockMvc.perform(post("/api/caseInfo_update").cookie(new Cookie("AuthToken", token)).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()))));

        // ケース2: knjjh_id が null
        param = createBaseParam();
        param.setKnjjh_id(null);
        mockMvc.perform(post("/api/caseInfo_update").cookie(new Cookie("AuthToken", token)).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()))));

        // ケース3: kkk_id が 空文字
        param = createBaseParam();
        param.setKkk_id("");
        mockMvc.perform(post("/api/caseInfo_update").cookie(new Cookie("AuthToken", token)).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()))));
    }

    /**
     * 異常系: パラメータが不正な形式(パターン)の場合にバリデーションエラーが発生すること。
     * <p>
     * 条件: 半角英数を期待する項目に全角文字を設定する。
     * 期待結果: HTTPステータス200、内部エラーコードがVALIDATION_ERROR(400)となる。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_ValidationError_Pattern() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setKnjjh_id("全角文字"); // @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING) に違反

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.VALIDATION_ERROR.getInternalErrorCode()))));
    }

    /**
     * 正常系: 投与(処方)回数が不正な値でも更新できること。
     * <p>
     * 条件: 投与回数に、過去の最大投与回数+2の値を設定する。
     * 期待結果: HTTPステータス200、内部エラーコードが"200"となる。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_InputCheckError_ToyoCnt() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setToyo_cnt("3"); // 過去の最大(1)+2はエラー

        mockMvc.perform(post("/api/caseInfo_update")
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
    void testUpdateCaseInfo_InputCheckError_NextToyoYmd() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNext_toyo_ymd("20251013"); // 処方日(10/14)より前の日付

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.NEXT_TOYO_YMD_INVALID_ERROR.getInternalErrorCode()))));
    }

    /**
     * 異常系: 更新対象の症例情報(TR_SP_HIS)が存在しない場合にシステムエラーが発生すること。
     * <p>
     * 条件: DBのTR_SP_HISテーブルに存在しないIDを指定する。
     * 期待結果: 0件更新となり、HTTPステータス200、内部エラーコードがSYSTEM_ERROR(500)となる。
     * </p>
     */
    @Test
    void testUpdateCaseInfo_HisRecordNotFound() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(HIS_NOT_FOUND_ID); // TR_SP_HISに存在しないID
        param.setKnjjh_id("KNJ002");
        param.setKkk_id("1002");

        mockMvc.perform(post("/api/caseInfo_update")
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
    void testUpdateCaseInfo_SalesRecordNotFound() throws Exception {
        CommonUpdateCaseRequestParameter param = createBaseParam();
        param.setNohinkahi_joho_id(SALES_NOT_FOUND_ID); // TR_SP_HANBAI_JISSEKI_INFに存在しないID
        param.setKnjjh_id("KNJ003");
        param.setKkk_id("1003");

        mockMvc.perform(post("/api/caseInfo_update")
                .cookie(new Cookie("AuthToken", generateToken(TEST_USER_ID, 3, "1003")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(param)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(InternalErrorCode.SYSTEM_ERROR.getInternalErrorCode()))));
    }
}
