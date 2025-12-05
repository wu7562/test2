package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientSalesInf;
import com.collaboportal.spnohin.model.PatientSalesInfRequestParameter;
import com.collaboportal.spnohin.repository.PatientSalesInfMapper;
import com.collaboportal.spnohin.service.PatientSalesInfService;
import com.collaboportal.spnohin.service.PatientSalesInfService.NabuIdFoundException;
import com.collaboportal.spnohin.service.PatientSalesInfServiceImpl;

/**
 * 患者営業情報初期表示API (/api/kanja_inf_init) のコントローラーテストクラス。
 * 
 * このクラスは、患者営業情報取得機能に関する正常系および異常系のテストシナリオを網羅します。
 * 
 */
@Transactional
@Sql("/sql/PatientSalesInfControllerTest.sql")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class PatientSalesInfControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 正常系: 1件取得
     * データベースに存在する一意のキーで検索を行い、
     * 対応する患者営業情報が1件正しく返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_Success_ReturnsOneRecord() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N01")
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.lst_shoki_inf.length()").value(1))
                .andExpect(jsonPath("$.lst_shoki_inf[0].tokuisaki_nm", is("テスト得意先")))
                .andExpect(jsonPath("$.lst_shoki_inf[0].tokuisaki_cod", is("T001111")))
                .andExpect(jsonPath("$.lst_shoki_inf[0].syohin_nm", is("テスト薬品A")))
                .andExpect(jsonPath("$.lst_shoki_inf[0].syohin_ryo", is("10mg")))
                .andExpect(jsonPath("$.lst_shoki_inf[0].hanbai_nm").value("10"));
    }

    /**
     * 異常系: 404 Not Found 0件取得
     * データベースに存在しないキーで検索を行い、
     * 結果が0件となり、API仕様書で定められた内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound() throws Exception {
        // API仕様書に基づき、0件取得時は内部エラーコード404が返却されることを期待する
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B99") // DBに存在しないデータ
                .param("dpy_kno_gb", "K99")
                .param("dpy_no", "N99")
                .param("dpy_lno", "L9")
                .param("dpy_ymd", "20250101")
                .param("dpy_uriage_ymd", "20250101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)))
                .andExpect(jsonPath("$.lst_shoki_inf").doesNotExist());
    }

    /**
     * 異常系: 220エラー 登録済み (nabu_idあり)
     * 既に患者ID登録済みのデータを検索するテスト。
     * API仕様書で定められた内部エラーコード「220」と、登録済みのnabu_idが返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_AlreadyRegistered() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B02")
                .param("dpy_kno_gb", "K02")
                .param("dpy_no", "N02")
                .param("dpy_lno", "L2")
                .param("dpy_ymd", "20250927")
                .param("dpy_uriage_ymd", "20250927"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("220")))
                .andExpect(jsonPath("$.nabu_id").value("381731a3-698a-4883-a42a-455e1614a81b"));
    }

    /**
     * 異常系: 404 Not Found (伝票番号(BNO)不一致)
     * 伝票番号(BNO)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongDpyBno() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B99") // この項目のみ不正
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N01")
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (伝票年月日(YMD)不一致)
     * 伝票年月日(YMD)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongDpyYmd() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N01")
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250101") // この項目のみ不正
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (伝票管理番号(KNO_GB)不一致)
     * 伝票管理番号(KNO_GB)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongDpyKnoGb() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K99") // この項目のみ不正
                .param("dpy_no", "N01")
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (伝票NO(NO)不一致)
     * 伝票NO(NO)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongDpyNo() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N99") // この項目のみ不正
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (伝票行NO(LNO)不一致)
     * 伝票行NO(LNO)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongDpyLno() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N01")
                .param("dpy_lno", "L9") // この項目のみ不正
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250926"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (売上年月日(URIAGE_YMD)不一致)
     * 売上年月日(URIAGE_YMD)のみが異なるキーで検索を行い、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_NotFound_WrongUriageYmd() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "N01")
                .param("dpy_lno", "L1")
                .param("dpy_ymd", "20250926")
                .param("dpy_uriage_ymd", "20250101")) // この項目のみ不正
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 404 Not Found (アクセス権限なし)
     * アクセス権限のない得意先コードを持つデータを検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    void testGetPatientSalesInf_Forbidden_NoAccessPermission() throws Exception {
        mockMvc.perform(get("/api/kanja_inf_init")
                .param("dpy_bno", "B03")
                .param("dpy_kno_gb", "K03")
                .param("dpy_no", "N03")
                .param("dpy_lno", "L3")
                .param("dpy_ymd", "20250928")
                .param("dpy_uriage_ymd", "20250928"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    @DisplayName("PatientSalesInfControllerの単体テスト")
    static class ControllerUnitTest {

        @InjectMocks
        private PatientSalesInfController patientSalesInfController;

        @Mock
        private PatientSalesInfService patientSalesInfService;

        @Test
        @DisplayName("正常系: サービスが正常に結果を返す場合")
        void testGetPatientSalesInf_ServiceSuccess() {
            // Arrange
            PatientSalesInfRequestParameter param = new PatientSalesInfRequestParameter("B01", "K01", "N01", "L1",
                    "20250926", "20250926");
            CList<PatientSalesInf> serviceResult = new CList<>();
            serviceResult.add(new PatientSalesInf());
            when(patientSalesInfService.getPatientSalesInf(param)).thenReturn(serviceResult);

            // Act
            com.collaboportal.spnohin.model.PatientSalesInfResponseBody response = patientSalesInfController
                    .getPatientSalesInf(param);

            // Assert
            org.junit.jupiter.api.Assertions.assertNotNull(response);
            org.junit.jupiter.api.Assertions.assertEquals("200", response.getNb_err_cod());
            org.junit.jupiter.api.Assertions.assertNotNull(response.getLst_shoki_inf());
        }

        @Test
        @DisplayName("異常系: サービスがNabuIdFoundExceptionをスローする場合")
        void testGetPatientSalesInf_ServiceThrowsNabuIdFoundException() {
            // Arrange
            PatientSalesInfRequestParameter param = new PatientSalesInfRequestParameter("B01", "K01", "N01", "L1",
                    "20250926", "20250926");
            String nabuId = "test-nabu-id";
            when(patientSalesInfService.getPatientSalesInf(param)).thenThrow(new NabuIdFoundException(nabuId));

            // Act
            com.collaboportal.spnohin.model.PatientSalesInfResponseBody response = patientSalesInfController
                    .getPatientSalesInf(param);

            // Assert
            org.junit.jupiter.api.Assertions.assertNotNull(response);
            org.junit.jupiter.api.Assertions.assertEquals("220", response.getNb_err_cod());
            org.junit.jupiter.api.Assertions.assertEquals(nabuId, response.getNabu_id());
        }
    }

    // ====================================================================================================
    // Service Layer Unit Tests
    // ====================================================================================================

    @Nested
    @ExtendWith(MockitoExtension.class)
    static class ServiceTest {

        @InjectMocks
        private PatientSalesInfServiceImpl patientSalesInfService;

        @Mock
        private PatientSalesInfMapper patientSalesInfMapper;

        @Test
        @DisplayName("正常系: nabu_idなしのリストを返す場合")
        void testGetPatientSalesInf_Success_NoNabuId() {
            // Arrange
            PatientSalesInfRequestParameter param = new PatientSalesInfRequestParameter("B01", "K01", "N01", "L1",
                    "20250926", "20250926");
            CList<PatientSalesInf> resultList = new CList<>();
            resultList.add(new PatientSalesInf()); // nabu_idなしのデータを追加
            when(patientSalesInfMapper.getPatientSalesInf(any(PatientSalesInfRequestParameter.class),
                    any(String.class)))
                    .thenReturn(resultList);

            // Act
            CList<PatientSalesInf> result = patientSalesInfService.getPatientSalesInf(param);

            // Assert
            org.junit.jupiter.api.Assertions.assertNotNull(result);
            org.junit.jupiter.api.Assertions.assertEquals(1, result.size());
        }

        @Test
        @DisplayName("異常系: マッパーが空のリストを返す場合、CommonExceptionがスローされる")
        void testGetPatientSalesInf_EmptyList_ThrowsException() {
            // Arrange
            PatientSalesInfRequestParameter param = new PatientSalesInfRequestParameter("B01", "K01", "N01", "L1",
                    "20250926", "20250926");
            CList<PatientSalesInf> emptyList = new CList<>();
            when(patientSalesInfMapper.getPatientSalesInf(any(PatientSalesInfRequestParameter.class),
                    any(String.class)))
                    .thenReturn(emptyList);

            // Act & Assert
            assertThrows(com.collaboportal.common.exception.CommonException.class, () -> {
                patientSalesInfService.getPatientSalesInf(param);
            });
        }

        /**
         * 異常系: nabu_idが検出された場合にNabuIdFoundExceptionをスローする
         * マッパーがnabu_idを含むリストを返した際に、
         * サービスが正しくNabuIdFoundExceptionをスローすることを検証する。
         */
        @Test
        @DisplayName("異常系: nabu_idが検出された場合にNabuIdFoundExceptionをスローする")
        void testGetPatientSalesInf_ThrowsNabuIdFoundException() {
            // Arrange
            PatientSalesInfRequestParameter param = new PatientSalesInfRequestParameter("B01", "K01", "N01", "L1",
                    "20250926", "20250926");
            CList<PatientSalesInf> resultWithNabuId = new CList<>();
            PatientSalesInf data = new PatientSalesInf();
            data.setNabu_id("test-nabu-id");
            resultWithNabuId.add(data);

            // any(String.class) を使用して、shozokulist パラメータのマッチングを柔軟にする
            when(patientSalesInfMapper.getPatientSalesInf(any(PatientSalesInfRequestParameter.class),
                    any(String.class)))
                    .thenReturn(resultWithNabuId);

            // Act & Assert
            assertThrows(NabuIdFoundException.class, () -> {
                patientSalesInfService.getPatientSalesInf(param);
            });
        }
    }
}
