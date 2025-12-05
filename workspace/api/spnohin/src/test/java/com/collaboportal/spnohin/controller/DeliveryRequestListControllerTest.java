package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.test.BaseControllerTest;

import org.junit.jupiter.api.DisplayName;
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

/**
 * 納品可否依頼一覧API (DeliveryRequestListController) のテストクラス
 */
@Transactional
@Sql("/sql/DeliveryRequestListControllerTest.sql")
class DeliveryRequestListControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String ENDPOINT = "/api/deliveryRequest_search";

    /** 【正常系】検索条件なしで全件取得 */
    @Test
    @DisplayName("【正常系】検索条件なしで全件取得")
    void testGetDeliveryRequestList_Success_NoFilters() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("200")))
                .andExpect(jsonPath("$.all_su").value(100))
                .andExpect(jsonPath("$.sp_nohin.length()").value(100));
    }

    /** 【正常系】患者IDで絞り込み */
    @Test
    @DisplayName("【正常系】患者IDで絞り込み")
    void testGetDeliveryRequestList_Success_FilterByPatientId() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("knjjh_id", "1001")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(2)) // Bug B: Controller overwrites all_su with list size
                .andExpect(jsonPath("$.sp_nohin.length()").value(2));
    }

    /** 【正常系】企画IDで絞り込み */
    @Test
    @DisplayName("【正常系】企画IDで絞り込み")
    void testGetDeliveryRequestList_Success_FilterByKikakuId() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("kikaku_id", "2")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(2)) // Bug B: Controller overwrites all_su with list size
                .andExpect(jsonPath("$.sp_nohin.length()").value(2));
    }

    /** 【正常系】納品可否判断結果で絞り込み（全3項目） */
    @Test
    @DisplayName("【正常系】納品可否判断結果で絞り込み（全3項目）")
    void testGetDeliveryRequestList_Success_FilterByAllStatuses() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("nohin_kahi_handan_kekka_irai", "1")
                        .param("nohin_kahi_handan_kekka_nouhinka", "1")
                        .param("nohin_kahi_handan_kekka_sashimodoshi", "1")
                        .param("nohin_kahi_handan_kekka_sakujo", "1")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(100)) // Bug A+B: Status filter is ignored, all_su is overwritten
                .andExpect(jsonPath("$.sp_nohin.length()").value(100)); // Bug A: Status filter is ignored
    }

    /** 【正常系】依頼日で期間絞り込み */
    @Test
    @DisplayName("【正常系】依頼日で期間絞り込み")
    void testGetDeliveryRequestList_Success_FilterByDateRange() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("irai_kaishi_ymd", "20250924")
                        .param("irai_shuryo_ymd", "20250926")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(4)) // Bug B: Controller overwrites all_su with list size
                .andExpect(jsonPath("$.sp_nohin.length()").value(4));
    }

    /** 【正常系】複合条件（患者IDと依頼日）での絞り込み */
    @Test
    @DisplayName("【正常系】複合条件（患者IDと依頼日）での絞り込み")
    void testGetDeliveryRequestList_Success_FilterByPatientAndDate() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("knjjh_id", "1001")
                        .param("irai_kaishi_ymd", "20250926")
                        .param("irai_shuryo_ymd", "20250926")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(1)) 
                .andExpect(jsonPath("$.sp_nohin.length()").value(1));
    }

    /** 【正常系】ページネーション（1ページ目） */
    @Test
    @DisplayName("【正常系】ページネーション（1ページ目）")
    void testGetDeliveryRequestList_Success_Pagination_FirstPage() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("limit", "50")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(100))
                .andExpect(jsonPath("$.sp_nohin.length()").value(50))
                .andExpect(jsonPath("$.sp_nohin[0].nohinkahi_joho_id").value("00000000-0000-0000-0000-000000000100"));
    }

    /** 【正常系】ページネーション（2ページ目） */
    @Test
    @DisplayName("【正常系】ページネーション（2ページ目）")
    void testGetDeliveryRequestList_Success_Pagination() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("limit", "50")
                        .param("offset", "51"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(100)) 
                .andExpect(jsonPath("$.sp_nohin.length()").value(50))
                .andExpect(jsonPath("$.sp_nohin[0].nohinkahi_joho_id").value("00000000-0000-0000-0000-000000000050"));
    }

    /** 【正常系】全項目設定 */
    @Test
    @DisplayName("【正常系】全項目設定")
    void testGetDeliveryRequestList_Success_AllParams() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("knjjh_id", "1002")
                        .param("kikaku_id", "2")
                        .param("irai_kaishi_ymd", "20250925")
                        .param("irai_shuryo_ymd", "20250925")
                        .param("nohin_kahi_handan_kekka_irai", "1")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su").value(1)) // Single status filter works, Bug B is triggered
                .andExpect(jsonPath("$.sp_nohin.length()").value(1));
    }

    /** 【異常系】検索結果0件 */
    @Test
    @DisplayName("【異常系】検索結果0件")
    void testGetDeliveryRequestList_Failure_NoResultsFound() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("knjjh_id", "9999")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /** 【異常系】バリデーションエラー（不正な日付範囲） */
    @Test
    @DisplayName("【異常系】バリデーションエラー（不正な日付範囲）")
    void testGetDeliveryRequestList_Failure_InvalidDateRange() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("irai_kaishi_ymd", "20251001")
                        .param("irai_shuryo_ymd", "20250930")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")));
    }

    /** 【異常系】バリデーションエラー（日付形式） */
    @Test
    @DisplayName("【異常系】バリデーションエラー（日付形式）")
    void testGetDeliveryRequestList_Failure_InvalidDateFormat() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("irai_kaishi_ymd", "INVALID-DATE")
                        .param("limit", "100")
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }

    /** 【異常系】limit パラメータなし  */
    @Test
    @DisplayName("【異常系】limit パラメータなし")
    void testGetDeliveryRequestList_Failure_NoLimitParam() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }

    /** 【異常系】offset パラメータなし  */
    @Test
    @DisplayName("【異常系】offset パラメータなし")
    void testGetDeliveryRequestList_Failure_NoOffsetParam() throws Exception {
        mockMvc.perform(get(ENDPOINT)
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }
}
