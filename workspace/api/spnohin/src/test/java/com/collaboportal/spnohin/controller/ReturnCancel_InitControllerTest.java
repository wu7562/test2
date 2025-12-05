
package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.collaboportal.common.ConfigManager;
import com.collaboportal.common.context.CommonContext;
import com.collaboportal.common.context.web.BaseRequest;
import com.collaboportal.common.context.web.BaseResponse;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.collaboportal.spnohin.model.ReturnCancel_InitRequestParameter;
import com.collaboportal.spnohin.repository.ReturnCancel_InitMapper;
import com.collaboportal.spnohin.service.ReturnCancel_InitService;
import com.collaboportal.spnohin.service.ReturnCancel_InitServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;

/**
 * 受注取消・返品 初期表示API (/api/return_cancel_inf_init) のコントローラーテストクラス。
 * このクラスは、受注取消・返品の初期表示機能に関する正常系および異常系のテストシナリオを網羅します。
 */
@Transactional
@Sql("/sql/ReturnCancel_InitControllerTest.sql")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class ReturnCancel_InitControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 正常系: nohinkahi_id指定で1件取得
     * データベースに存在する {@code nohinkahi_id} で検索を行い、
     * 対応する受注取消・返品情報が1件正しく返却されることを検証する。
     * 関連する販売実績が集計されることも併せて検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: nohinkahi_id指定で1件取得 (販売実績あり)")
    void testGetInitInfo_byNohinkahiId_Success() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("nohinkahi_id", "NOHIN001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.del_re_inf.length()").value(1))
                // 納品可否判断情報テーブルからの項目
                .andExpect(jsonPath("$.del_re_inf[0].tok_nm", is("納品先施設名０１")))
                .andExpect(jsonPath("$.del_re_inf[0].tok_cod", is("TOK001")))
                .andExpect(jsonPath("$.del_re_inf[0].seihin_nm", is("テスト製品０１")))
                .andExpect(jsonPath("$.del_re_inf[0].kikaku_ryo", is("100mg")))
                .andExpect(jsonPath("$.del_re_inf[0].kanja_id", is("KANJA001")))
                .andExpect(jsonPath("$.del_re_inf[0].shoho_iryo_nm", is("処方元医療機関０１")))
                .andExpect(jsonPath("$.del_re_inf[0].shinryoka_nm", is("診療科０１")))
                .andExpect(jsonPath("$.del_re_inf[0].ishi_nm", is("医師０１")))
                .andExpect(jsonPath("$.del_re_inf[0].nohin_day", is("20251001")))
                .andExpect(jsonPath("$.del_re_inf[0].shiten_tanto_nm", is("スズケン支店・担当者０１")))
                .andExpect(jsonPath("$.del_re_inf[0].chumon_nm", is("10")))
                .andExpect(jsonPath("$.del_re_inf[0].torikeshi_status", is("0")))
                .andExpect(jsonPath("$.del_re_inf[0].torikeshi_ryo", is("0")))
                .andExpect(jsonPath("$.del_re_inf[0].uriage_day", is("20251003")))
                .andExpect(jsonPath("$.del_re_inf[0].dpy_ymd", is("20251002")))
                .andExpect(jsonPath("$.del_re_inf[0].henpin_status", is("0")))
                .andExpect(jsonPath("$.del_re_inf[0].hanbai_nm").value(15)) // 8 + 7
                .andExpect(jsonPath("$.del_re_inf[0].henpin_ryo").value(3)) // 1 + 2
                .andExpect(jsonPath("$.del_re_inf[0].denpyo_bango", is("N01-B01-K01")))
                .andExpect(jsonPath("$.del_re_inf[0].dpy_lno", is("L1")))
                .andExpect(jsonPath("$.del_re_inf[0].eigyobu_nm", is("テスト営業部")))
                .andExpect(jsonPath("$.del_re_inf[0].shiten_nm", is("テスト支店")))
                .andExpect(jsonPath("$.del_re_inf[0].tanto_nm", is("テスト担当者")));
    }

    /**
     * 正常系: nohinkahi_id指定で1件取得 (販売実績なし)
     * 販売実績のない {@code nohinkahi_id} で検索を行い、
     * LEFT JOIN により販売実績関連の項目がnullで返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: nohinkahi_id指定で1件取得 (販売実績なし)")
    void testGetInitInfo_byNohinkahiId_Success_NoSalesRecord() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("nohinkahi_id", "NOHIN005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.del_re_inf.length()").value(1))
                .andExpect(jsonPath("$.del_re_inf[0].tok_nm", is("納品先施設名０５")))
                // 販売実績関連がnullであること
                .andExpect(jsonPath("$.del_re_inf[0].hanbai_nm").value(nullValue()))
                .andExpect(jsonPath("$.del_re_inf[0].eigyobu_nm").value(nullValue()));
    }

    /**
     * 正常系: 伝票キー指定で1件取得
     * データベースに存在する伝票キーで検索を行い、
     * 対応する受注取消・返品情報が1件正しく返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 伝票キー指定で1件取得")
    void testGetInitInfo_byDenpyoKey_Success() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N10")
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.del_re_inf.length()").value(1))
                .andExpect(jsonPath("$.del_re_inf[0].tokuisaki_nm", is("得意先略名１０")))
                .andExpect(jsonPath("$.del_re_inf[0].tokuisaki_cod", is("TOK002")))
                .andExpect(jsonPath("$.del_re_inf[0].syohin_nm", is("商品名１０")))
                .andExpect(jsonPath("$.del_re_inf[0].syohin_ryo", is("規格容量１０")))
                .andExpect(jsonPath("$.del_re_inf[0].uriage_day", is("20251011")))
                .andExpect(jsonPath("$.del_re_inf[0].denpyo_bango", is("N10-B10-K10")))
                .andExpect(jsonPath("$.del_re_inf[0].eigyobu_nm", is("テスト営業部")))
                .andExpect(jsonPath("$.del_re_inf[0].shiten_nm", is("テスト支店")))
                .andExpect(jsonPath("$.del_re_inf[0].tanto_nm", is("テスト担当者")))
                .andExpect(jsonPath("$.del_re_inf[0].hanbai_nm").value(100))
                .andExpect(jsonPath("$.del_re_inf[0].henpin_ryo").value(5))
                .andExpect(jsonPath("$.del_re_inf[0].henpin_status", is("1")));
    }

    /**
     * 異常系: 0件取得 (nohinkahi_idが存在しない)
     * データベースに存在しない {@code nohinkahi_id} で検索を行い、
     * 結果が0件となり、API仕様書で定められた内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: nohinkahi_idが存在せず0件取得")
    void testGetInitInfo_byNohinkahiId_NotFound() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("nohinkahi_id", "NOHIN999")) // 存在しないID
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)))
                .andExpect(jsonPath("$.del_re_inf").doesNotExist());
    }

    /**
     * 異常系: 0件取得 (伝票キーが全て存在しない)
     * データベースに存在しない伝票キーで検索を行い、
     * 結果が0件となり、API仕様書で定められた内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キーが全て存在せず0件取得")
    void testGetInitInfo_byDenpyoKey_NotFound() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B99") // 存在しないキー
                .param("dpy_kno_gb", "K99")
                .param("dpy_no", "N99")
                .param("dpy_lno", "L99")
                .param("dpy_ymd", "20250101")
                .param("dpy_uriage_ymd", "20250101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.del_re_inf").doesNotExist());
    }

    /**
     * 異常系: 404 Not Found 0件取得 (SQL条件不一致)
     * 取得対象外の納品可否判断結果を持つ {@code nohinkahi_id} で検索を行い、
     * 結果が0件となり、内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: SQL条件不一致（納品可否判断結果）で0件取得")
    void testGetInitInfo_byNohinkahiId_Error_HandanKekkaMismatch() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("nohinkahi_id", "NOHIN003")) // 判断結果が対象外のデータ
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.del_re_inf").doesNotExist());

    }

    /**
     * 異常系: 404 Not Found 0件取得 (アクセス権限なし)
     * アクセス権限のない得意先コードに紐づく {@code nohinkahi_id} で検索を行い、
     * 結果が0件となり、内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: アクセス権限なし(nohinkahi_id指定)で0件取得")
    void testGetInitInfo_byNohinkahiId_Error_NoAccess() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("nohinkahi_id", "NOHIN004")) // アクセス不可の得意先を持つデータ
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.del_re_inf").doesNotExist());
    }

    /**
     * 異常系: 0件取得 (伝票部No不一致)
     * 伝票部Noのみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で伝票部Noのみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongDpyBno() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B99") // この項目のみ不正
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N10")
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (伝票課No不一致)
     * 伝票課Noのみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で伝票課Noのみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongDpyKnoGb() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K99") // この項目のみ不正
                .param("dpy_no", "N10")
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (伝票No不一致)
     * 伝票Noのみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で伝票Noのみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongDpyNo() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N99") // この項目のみ不正
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (伝票行No不一致)
     * 伝票行Noのみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で伝票行Noのみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongDpyLno() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N10")
                .param("dpy_lno", "L99") // この項目のみ不正
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (伝票年月日不一致)
     * 伝票年月日のみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で伝票年月日のみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongDpyYmd() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N10")
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20250101") // この項目のみ不正
                .param("dpy_uriage_ymd", "20251011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (売上計上年月日不一致)
     * 売上計上年月日のみが異なるキーで検索し、結果が0件となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 伝票キー検索で売上計上年月日のみ不一致")
    void testGetInitInfo_byDenpyoKey_Error_WrongUriageYmd() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B10")
                .param("dpy_kno_gb", "K10")
                .param("dpy_no", "N10")
                .param("dpy_lno", "L10")
                .param("dpy_ymd", "20251010")
                .param("dpy_uriage_ymd", "20250101")) // この項目のみ不正
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /**
     * 異常系: 0件取得 (アクセス権限なし)
     * アクセス権限のない得意先コードに紐づく伝票キーで検索を行い、
     * 結果が0件となり、内部エラーコード「404」が返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: アクセス権限なし(伝票キー指定)で0件取得")
    void testGetInitInfo_byDenpyoKey_Error_NoAccess() throws Exception {
        mockMvc.perform(get("/api/return_cancel_inf_init")
                .param("dpy_bno", "B11")
                .param("dpy_kno_gb", "K11")
                .param("dpy_no", "N11")
                .param("dpy_lno", "L11")
                .param("dpy_ymd", "20251111")
                .param("dpy_uriage_ymd", "20251112"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    @DisplayName("ReturnCancel_InitControllerの単体テスト")
    static class ControllerUnitTest {

        @InjectMocks
        private ReturnCancel_InitController returnCancel_InitController;

        @Mock
        private ReturnCancel_InitService returnCancel_InitService;

        @Test
        @DisplayName("正常系: サービス呼び出し")
        void testGetReturnCancel_Init() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter(null, null, null, null,
                    null, null, null);
            CList<ReturnCancel_Init> resultList = new CList<>();
            resultList.add(new ReturnCancel_Init());
            Mockito.when(returnCancel_InitService.getReturnCancel_Init(param)).thenReturn(resultList);

            // Act
            com.collaboportal.spnohin.model.ReturnCancel_InitResponseBody response = returnCancel_InitController
                    .getReturnCancel_Init(param);

            // Assert
            Assertions.assertNotNull(response);
            Assertions.assertNotNull(response.getDel_re_inf());
        }
    }

    // ====================================================================================================
    // Service Layer Unit Tests
    // ====================================================================================================

    @Nested
    @ExtendWith(MockitoExtension.class)
    @DisplayName("ReturnCancel_InitServiceImplのテスト")
    static class ServiceTest {

        @InjectMocks
        private ReturnCancel_InitServiceImpl returnCancel_InitService;

        @Mock
        private ReturnCancel_InitMapper returnCancel_InitMapper;

        @org.junit.jupiter.api.BeforeEach
        void setUp() {
            // Create a mock BaseRequest
            BaseRequest mockRequest = Mockito.mock(BaseRequest.class);
            // Configure it to return null for getCookieValue to avoid NPE
            Mockito.when(mockRequest.getCookieValue(ArgumentMatchers.anyString())).thenReturn(null);

            // Set up a dummy CommonContext that uses the mock request
            ConfigManager.setCommonContext(new CommonContext() {
                @Override
                public BaseRequest getRequest() {
                    return mockRequest;
                }

                @Override
                public BaseResponse getResponse() {
                    return null;
                }

                @Override
                public boolean matchPath(String pattern, String path) {
                    return false;
                }

                @Override
                public boolean isValid() {
                    return true;
                }
            });

            // Set the log level to DEBUG for the service class to ensure the debug
            // statement is covered.
            Logger logger = (Logger) LoggerFactory.getLogger(ReturnCancel_InitServiceImpl.class);
            logger.setLevel(Level.DEBUG);
        }

        @org.junit.jupiter.api.AfterEach
        void tearDown() {
            // Clean up the context
            ConfigManager.clearContext();

            // Reset the log level after the test to avoid side effects.
            Logger logger = (Logger) LoggerFactory.getLogger(ReturnCancel_InitServiceImpl.class);
            logger.setLevel(null);
        }

        @Test
        @DisplayName("正常系: nohinkahi_id指定で依頼情報を取得")
        void testGetReturnCancel_Init_withNohinkahiId_Success() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter("NOHIN001", null, null,
                    null, null, null, null);
            CList<ReturnCancel_Init> resultList = new CList<>();
            resultList.add(new ReturnCancel_Init());
            Mockito.when(returnCancel_InitMapper.irai_inf(ArgumentMatchers.any(), ArgumentMatchers.anyString()))
                    .thenReturn(resultList);

            // Act
            CList<ReturnCancel_Init> result = returnCancel_InitService.getReturnCancel_Init(param);

            // Assert
            Assertions.assertNotNull(result);
            Assertions.assertFalse(result.isEmpty());
        }

        @Test
        @DisplayName("異常系: nohinkahi_id指定で依頼情報が0件の場合、CommonExceptionがスローされる")
        void testGetReturnCancel_Init_withNohinkahiId_ThrowsException() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter("NOHIN001", null, null,
                    null, null, null, null);
            CList<ReturnCancel_Init> emptyList = new CList<>();
            Mockito.when(returnCancel_InitMapper.irai_inf(ArgumentMatchers.any(), ArgumentMatchers.anyString()))
                    .thenReturn(emptyList);

            // Act & Assert
            Assertions.assertThrows(CommonException.class, () -> {
                returnCancel_InitService.getReturnCancel_Init(param);
            });
        }

        @Test
        @DisplayName("正常系: 伝票キー指定で販売実績を取得")
        void testGetReturnCancel_Init_withoutNohinkahiId_Success() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter(null, "B10", "K10", "N10",
                    "L10", "20251010", "20251011");
            CList<ReturnCancel_Init> resultList = new CList<>();
            resultList.add(new ReturnCancel_Init());
            Mockito.when(returnCancel_InitMapper.hanbai_inf(ArgumentMatchers.any(), ArgumentMatchers.anyString()))
                    .thenReturn(resultList);

            // Act
            CList<ReturnCancel_Init> result = returnCancel_InitService.getReturnCancel_Init(param);

            // Assert
            Assertions.assertNotNull(result);
            Assertions.assertFalse(result.isEmpty());
        }

        @Test
        @DisplayName("正常系: nohinkahi_idが空文字の場合、販売実績を取得")
        void testGetReturnCancel_Init_withEmptyNohinkahiId_Success() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter("", "B10", "K10", "N10",
                    "L10", "20251010", "20251011");
            CList<ReturnCancel_Init> resultList = new CList<>();
            resultList.add(new ReturnCancel_Init());
            Mockito.when(returnCancel_InitMapper.hanbai_inf(ArgumentMatchers.any(), ArgumentMatchers.anyString()))
                    .thenReturn(resultList);

            // Act
            CList<ReturnCancel_Init> result = returnCancel_InitService.getReturnCancel_Init(param);

            // Assert
            Assertions.assertNotNull(result);
            Assertions.assertFalse(result.isEmpty());
        }

        @Test
        @DisplayName("異常系: 伝票キー指定で販売実績が0件の場合、CommonExceptionがスローされる")
        void testGetReturnCancel_Init_withoutNohinkahiId_ThrowsException() {
            // Arrange
            ReturnCancel_InitRequestParameter param = new ReturnCancel_InitRequestParameter(null, "B10", "K10", "N10",
                    "L10", "20251010", "20251011");
            CList<ReturnCancel_Init> emptyList = new CList<>();
            Mockito.when(returnCancel_InitMapper.hanbai_inf(ArgumentMatchers.any(), ArgumentMatchers.anyString()))
                    .thenReturn(emptyList);

            // Act & Assert
            Assertions.assertThrows(CommonException.class, () -> {
                returnCancel_InitService.getReturnCancel_Init(param);
            });
        }

        @Test
        @DisplayName("異常系: パラメータがnullの場合、NullPointerExceptionがスローされる")
        void testGetReturnCancel_Init_withNullParam_ThrowsException() {
            // Act & Assert
            Assertions.assertThrows(NullPointerException.class, () -> {
                returnCancel_InitService.getReturnCancel_Init(null);
            });
        }
    }
}
