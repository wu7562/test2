package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.model.PatientIdSearchRequestParameter;
import com.collaboportal.spnohin.model.PatientIdSearchResponseBody;
import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.collaboportal.common.exception.CommonException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientIdSearch;
import com.collaboportal.spnohin.repository.PatientIdSearchMapper;
import com.collaboportal.spnohin.service.PatientIdSearchServiceImpl;

@Transactional
@Sql("/sql/PatientIdSearchControllerTest.sql")
class PatientIdSearchControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 正常系: 患者情報のみ１件取得できるケース
     * 納品可否判断情報テーブル(TR_SP_CHUMON)に該当データが存在せず、
     * 患者情報テーブル(KANJA_JOHO)にのみデータが存在する場合のテスト。
     * 患者情報から取得した項目が正しく返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 患者情報のみ取得できるケース")
    void testGetPatientIdSearch_success_onlyKanjaJoho() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.nohin_inf.length()").value(1))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_nm").value("テスト医療機関"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_cod").value("DCF001"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_shinryo_nm").value("診療科A"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_ishi_nm").value("医師A"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_yaku_nm").isEmpty());
    }

    /**
     * 正常系: 納品可否判断情報も１件取得できるケース
     * 患者情報と納品可否判断情報の両方にデータが存在する場合のテスト。
     * 納品可否判断情報から取得した全ての項目が正しく返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 納品可否判断情報も取得できるケース")
    void testGetPatientIdSearch_success_withNohinInfo() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ002")
                .param("kikaku_id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.nohin_inf.length()").value(1))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_nm").value("納品情報医療機関"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_cod").value("DCF002"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_shinryo_nm").value("納品診療科"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_ishi_nm").value("納品医師"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_yaku_nm").value("テスト製品"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_kkk_ryo").value("100mg"))
                .andExpect(jsonPath("$.nohin_inf[0].nb_sycd_new").value("NB001"))
                .andExpect(jsonPath("$.nohin_inf[0].jan_cod").value("JAN001"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_tokui_cod").value("TOK001"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_shiten_tanto").value("スズケンA支店 担当B"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_tokui_tel").value("03-1234-5678"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_tokui_fax").value("03-1234-5679"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_end_nm").value("エンドユーザー施設"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_biko1").value("備考1"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_biko2").value("備考2"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_biko3").value("備考3"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_biko4").value("備考4"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_biko5").value("備考5"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_zen_kahi").value("納品可"));
    }

    /**
     * 正常系: 複数の納品可否判断情報がある場合、最新の情報が１件取得されるケース
     * 納品可否判断情報が複数存在する場合、
     * I_KIBO_SHOHO_YOTEI_YMD（希望処方予定年月日）が最新のレコードが取得されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 複数の納品可否判断情報がある場合、最新の情報が取得されるケース")
    void testGetPatientIdSearch_success_multipleNohinInfo_returnsLatest() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ003")
                .param("kikaku_id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_nm").value("最新納品情報"));
    }

    /**
     * 異常系: 404 Not Foundエラーケース
     * データベースに存在しない患者IDで検索を行い、
     * レスポンスボディで返されるエラーコードが404 Not Foundとなることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 検索対象が見つからないため404エラー")
    void testGetPatientIdSearch_notFound() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ999")
                .param("kikaku_id", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                .andExpect(jsonPath("$.nohin_inf").isEmpty());
    }

    /**
     * 異常系: 400 Bad Requestエラーケース（必須チェック）
     * 必須パラメータである患者IDと企画IDに空文字を渡すことでバリデーションエラーを発生させ、
     * レスポンスボディで返されるエラーコードが400 Bad Requestとなることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: パラメータが空のため400エラー")
    void testGetPatientIdSearch_validationError() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "")
                .param("kikaku_id", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }

    /**
     * 正常系: 納品可否判断情報可否判断結果が「1」以外のため、患者情報のみ取得されるケース
     * I_NOHIN_KAHI_HANDAN_KEKKA（納品可否判断結果）が「1」（納品可）でない納品情報を持つ患者を検索するテスト。
     * JOINが不成立となり、患者情報のみが返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 納品可否判断結果が「1」以外のため、患者情報のみ取得されるケース")
    void testGetPatientIdSearch_success_onlyKanjaJoho_whenHandanKekkaNot1() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ005")
                .param("kikaku_id", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_nm").value("結果不正の患者医療機関"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_zen_kahi").value(nullValue()));
    }

    /**
     * 正常系: 納品可否情報削除日がNULLでないため、患者情報のみ取得されるケース
     * I_NOHINKAHI_JOHO_DLT_YMD（納品可否情報削除日）がNULLでない（削除済み）納品情報を持つ患者を検索するテスト。
     * JOINが不成立となり、患者情報のみが返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 納品可否判断情報が削除済みのため、患者情報のみ取得されるケース")
    void testGetPatientIdSearch_success_onlyKanjaJoho_whenNohinInfoDeleted() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ006")
                .param("kikaku_id", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_iryo_nm").value("納品削除の患者医療機関"))
                .andExpect(jsonPath("$.nohin_inf[0].nohin_zen_kahi").value(nullValue()));
    }

    /**
     * 異常系: 400 Bad Requestエラーケース（患者IDの形式チェック）
     * リクエストパラメータの患者IDに全角文字が含まれている場合にバリデーションエラーを発生させ、
     * レスポンスボディで返されるエラーコードが400 Bad Requestとなることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 患者IDが全角のため400エラー")
    void testGetPatientIdSearch_validationError_fullWidthChar() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "ＫＪ００１") // 全角
                .param("kikaku_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }

    /**
     * 異常系: 400 Bad Requestエラーケース（企画IDの形式チェック）
     * リクエストパラメータの企画IDに数字以外の文字が含まれている場合にバリデーションエラーを発生させ、
     * レスポンスボディで返されるエラーコードが400 Bad Requestとなることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 企画IDが数字以外のため400エラー")
    void testGetPatientIdSearch_validationError_nonNumericKikakuId() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "a")) // 数字以外
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }

    /**
     * 異常系: CommonExceptionがスローされるケース
     * DBに存在しない企画IDで検索を行い、CommonExceptionがスローされることを確認する
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: CommonExceptionがスローされるケース")
    void testGetPatientIdSearch_throwsCommonException() throws Exception {
        mockMvc.perform(get("/api/nohin_init")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    /**
     * 正常系: モデルクラスのテスト
     * Lombokによって自動生成されるメソッド（getter, コンストラクタ）を呼び出し、
     * カバレッジを100%にすることを目的としたテスト。
     */
    @Test
    @DisplayName("カバレッジ向上: モデルクラスのテスト")
    void testModelClassesForCoverage() {
        // --- PatientIdSearchRequestParameter ---
        String kanjaId = "KJ001";
        String kikakuId = "1";
        PatientIdSearchRequestParameter request = new PatientIdSearchRequestParameter(kanjaId, kikakuId);
        assertEquals(kanjaId, request.getKanja_id());
        assertEquals(kikakuId, request.getKikaku_id());

        // --- PatientIdSearchResponseBody ---
        // @NoArgsConstructorで生成される引数なしコンストラクタのテスト
        PatientIdSearchResponseBody responseNoArg = new PatientIdSearchResponseBody();
        assertNotNull(responseNoArg);

        // 成功時のコンストラクタとgetterのテスト
        PatientIdSearchResponseBody responseSuccess = new PatientIdSearchResponseBody(Collections.emptyList());
        assertNotNull(responseSuccess.getNohin_inf());

        // 異常時のコンストラクタのテスト
        String errorCode = String.valueOf(HttpStatus.NOT_FOUND.value());
        String errorMessage = "見つかりません";
        String errorLevel = Message.ERROR_LEVEL_WARNING;
        PatientIdSearchResponseBody responseError = new PatientIdSearchResponseBody(errorCode, errorMessage,
                errorLevel);
        assertEquals(errorCode, responseError.getNb_err_cod());
        assertEquals(errorMessage, responseError.getErr_msg());
        assertEquals(errorLevel, responseError.getErr_level());
    }

    // ====================================================================================================
    // Service Layer Tests (Workaround for coverage)
    // ====================================================================================================

    /**
     * Service - 正常系: マッパーがリストを返す場合
     */
    @Test
    @DisplayName("ServiceTest(Workaround) - 正常系: マッパーがリストを返す場合")
    void testService_mapperReturnsList() {
        // Arrange
        PatientIdSearchMapper mockMapper = org.mockito.Mockito.mock(PatientIdSearchMapper.class);
        PatientIdSearchServiceImpl service = new PatientIdSearchServiceImpl(mockMapper);
        PatientIdSearchRequestParameter param = new PatientIdSearchRequestParameter("KJ001", "1");
        CList<PatientIdSearch> expectedResult = new CList<>();
        expectedResult.add(new PatientIdSearch());
        when(mockMapper.getPatientIdSearch(any(PatientIdSearchRequestParameter.class))).thenReturn(expectedResult);

        // Act
        CList<PatientIdSearch> result = service.getPatientIdSearch(param);

        // Assert
        assertNotNull(result);
    }

    /**
     * Service - 正常系: マッパーが空のリストを返す場合、CommonExceptionがスローされる
     */
    @Test
    @DisplayName("ServiceTest(Workaround) - 正常系: マッパーが空のリストを返す場合、CommonExceptionがスローされる")
    void testService_mapperReturnsEmptyList_throwsException() {
        // Arrange
        PatientIdSearchMapper mockMapper = org.mockito.Mockito.mock(PatientIdSearchMapper.class);
        PatientIdSearchServiceImpl service = new PatientIdSearchServiceImpl(mockMapper);
        PatientIdSearchRequestParameter param = new PatientIdSearchRequestParameter("KJ001", "1");
        CList<PatientIdSearch> emptyList = new CList<>();
        when(mockMapper.getPatientIdSearch(any(PatientIdSearchRequestParameter.class))).thenReturn(emptyList);

        // Act & Assert
        assertThrows(CommonException.class, () -> {
            service.getPatientIdSearch(param);
        });
    }

    // ====================================================================================================
    // Service Layer Tests
    // ====================================================================================================

    @Nested
    @ExtendWith(MockitoExtension.class)
    @DisplayName("PatientIdSearchServiceImplのテスト")
    static class ServiceTest {

        @InjectMocks
        private PatientIdSearchServiceImpl patientIdSearchService;

        @Mock
        private PatientIdSearchMapper patientIdSearchMapper;

        @Test
        @DisplayName("正常系: マッパーがリストを返す場合")
        void testGetPatientIdSearch_mapperReturnsList() {
            // Arrange
            PatientIdSearchRequestParameter param = new PatientIdSearchRequestParameter("KJ001", "1");
            CList<PatientIdSearch> expectedResult = new CList<>();
            expectedResult.add(new PatientIdSearch());
            when(patientIdSearchMapper.getPatientIdSearch(any(PatientIdSearchRequestParameter.class)))
                    .thenReturn(expectedResult);

            // Act
            CList<PatientIdSearch> result = patientIdSearchService.getPatientIdSearch(param);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("正常系: マッパーが空のリストを返す場合、CommonExceptionがスローされる")
        void testGetPatientIdSearch_mapperReturnsEmptyList_throwsException() {
            // Arrange
            PatientIdSearchRequestParameter param = new PatientIdSearchRequestParameter("KJ001", "1");
            CList<PatientIdSearch> emptyList = new CList<>();
            when(patientIdSearchMapper.getPatientIdSearch(any(PatientIdSearchRequestParameter.class)))
                    .thenReturn(emptyList);

            // Act & Assert
            // CList#handleNotFoundは、リストが空の場合にCommonExceptionをスローする
            assertThrows(CommonException.class, () -> {
                patientIdSearchService.getPatientIdSearch(param);
            });
        }
    }
}