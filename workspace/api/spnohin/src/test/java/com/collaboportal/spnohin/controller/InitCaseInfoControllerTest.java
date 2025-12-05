package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/InitCaseInfoControllerTest.sql")
class InitCaseInfoControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String TARGET_URL = "/api/caseInfo_init";

    @Test
    @DisplayName("正常系: 症例情報が正常に取得できること")
    void testInitCaseInfo_Success() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.kikaku_id", is("101")))
                .andExpect(jsonPath("$.kikaku_mei", is("テスト企画")))
                .andExpect(jsonPath("$.knjjh_id", is("PATIENT-001")))
                .andExpect(jsonPath("$.shoho_moto_iryokikan_name", is("テスト病院")))
                .andExpect(jsonPath("$.shinryoka_mei", is("テスト診療科")))
                .andExpect(jsonPath("$.ishi_mei", is("テスト医師名")))
                .andExpect(jsonPath("$.seihin_mei", is("テスト製品/100mg")))
                .andExpect(jsonPath("$.toyo_vial_count", is("10")))
                .andExpect(jsonPath("$.nohin_ymd", is("2025/10/08")))
                .andExpect(jsonPath("$.nohinkahi_joho_id", is("00000000-0000-0000-0000-000000000001")))
                .andExpect(jsonPath("$.toyo_ymd", is("20251010")))
                .andExpect(jsonPath("$.toyo_ymd_flg", is("0")))
                .andExpect(jsonPath("$.shoho_ymd", is("20251011")))
                .andExpect(jsonPath("$.shoho_ymd_flg", is("0")))
                .andExpect(jsonPath("$.toyo_cnt", is("20")))
                .andExpect(jsonPath("$.toyo_cnt_flg", is("0")))
                .andExpect(jsonPath("$.toyo_amt", is("2")))
                .andExpect(jsonPath("$.shoho_days", is("3")))
                .andExpect(jsonPath("$.next_toyo_ymd", is("20251012")))
                .andExpect(jsonPath("$.next_toyo_ymd_flg", is("0")))
                .andExpect(jsonPath("$.tok_ryk_mei_kj", is("得意先施設名")))
                .andExpect(jsonPath("$.mr_rnrk_zku", is("MR連絡事項")))
                .andExpect(jsonPath("$.biko_1", is("備考1")))
                .andExpect(jsonPath("$.biko_2", is("備考2")))
                .andExpect(jsonPath("$.biko_3", is("備考3")))
                .andExpect(jsonPath("$.biko_4", is("備考4")))
                .andExpect(jsonPath("$.biko_5", is("備考5")));
    }

    @Test
    @DisplayName("正常系: 不明区分算出が機能していること")
    void testInitCaseInfo_UnknownFlagOn() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toyo_ymd_flg", is("0")))
                .andExpect(jsonPath("$.shoho_ymd_flg", is("0")))
                .andExpect(jsonPath("$.toyo_cnt_flg", is("1")))
                .andExpect(jsonPath("$.next_toyo_ymd_flg", is("1")));
    }

    @Test
    @DisplayName("【新規】初回納品依頼 and 症例登録表示: 投与(処方)回数が「NULL」で返されること")
    void testInitCaseInfo_FirstTime_NewCase() throws Exception {
        // TR_SP_HIS（症例情報）が存在せず、過去の症例もない患者ID・企画IDの組み合わせ
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.toyo_ymd").doesNotExist())
                .andExpect(jsonPath("$.shoho_ymd").doesNotExist())
                .andExpect(jsonPath("$.toyo_cnt", is(nullValue())));
    }

    @Test
    @DisplayName("【新規】初回納品依頼 and 症例閲覧表示: 投与(処方)回数が「症例情報．投与(処方)回数」で返されること")
    void testInitCaseInfo_FirstTime_ViewCase() throws Exception {
        // 初回納品だが、既に症例情報が存在するケース
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000040"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.toyo_cnt", is("1"))); // 症例情報に登録されている投与回数
    }

    @Test
    @DisplayName("【新規】二回目以降納品依頼 and 症例登録表示: 投与(処方)回数が「過去の最大投与(処方)回数 + 1」で返されること")
    void testInitCaseInfo_Subsequent_NewCase() throws Exception {
        // TR_SP_HIS（症例情報）は存在しないが、同じ患者ID・企画IDで過去の症例が存在する
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000050"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.toyo_cnt", is("3"))); // MAX(過去の投与回数) + 1
    }

    @Test
    @DisplayName("【新規】二回目以降納品依頼 and 症例閲覧表示: 投与(処方)回数が「症例情報．投与(処方)回数」で返されること")
    void testInitCaseInfo_Subsequent_ViewCase() throws Exception {
        // 過去にも納品があり、かつ今回の納品にも症例情報が紐づいている
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.toyo_cnt", is("20"))); // 今回の症例情報に登録されている投与回数
    }


    @Test
    @DisplayName("異常系: 販売実績データが存在しない場合、0件取得エラーとなること")
    void testInitCaseInfo_InnerJoinMissing_Hanbai() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                // TR_SP_CHUMON は存在するが TR_SP_HANBAI_JISSEKI_INF は存在しない
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000030"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                .andExpect(jsonPath("$.err_level", is("W")));
    }

    @Test
    @DisplayName("異常系: 該当データが0件の場合、0件取得エラーとなること")
    void testInitCaseInfo_NotFound() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000009999")) // 存在しないID
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                .andExpect(jsonPath("$.err_level", is("W")));
    }

    @Test
    @DisplayName("異常系: アクセス権限がない場合、0件取得エラーとなること")
    void testInitCaseInfo_AccessDenied() throws Exception {
        // このIDは存在するが、check_accessible関数でアクセスが拒否されるTOK_CODを持つ
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "00000000-0000-0000-0000-000000000002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                .andExpect(jsonPath("$.err_level", is("W")));
    }

    @Test
    @DisplayName("異常系: リクエストパラメータのバリデーションエラー")
    void testInitCaseInfo_ValidationError() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                .param("nohinkahi_joho_id", "")) // 空のパラメータ
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is("W")));
    }

}