package com.collaboportal.spnohin.controller;

//import com.collaboportal.common.error.InternalErrorCode;
//import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitRequestParameter;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitResponseBody;
import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/PatientConnectionCandidatesInitControllerTest.sql")
class PatientConnectionCandidatesInitControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("正常系: 未結合データが複数存在する場合、納品予定日の昇順で取得できる")
    void testPatientConnectionCandidatesInit_success_unconnected() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ001")
                .param("dpy_bno", "B01")
                .param("dpy_kno_gb", "K01")
                .param("dpy_no", "D01")
                .param("dpy_lno", "L01")
                .param("dpy_ymd", "20230101")
                .param("dpy_uriage_ymd", "20230101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.nohin_inf.length()").value(2))
                .andExpect(jsonPath("$.nohin_inf[0].uu_id").value("UUID002")) // 昇順なので日付が早い方
                .andExpect(jsonPath("$.nohin_inf[0].himozuke_kekka").value("未結合"))
                .andExpect(jsonPath("$.nohin_inf[1].uu_id").value("UUID001"));
    }

    @Test
    @DisplayName("正常系: 未結合がなく結合済データが存在する場合、納品予定日の降順で取得できる")
    void testPatientConnectionCandidatesInit_success_connected() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ002")
                .param("dpy_bno", "B02")
                .param("dpy_kno_gb", "K02")
                .param("dpy_no", "D02")
                .param("dpy_lno", "L02")
                .param("dpy_ymd", "20230201")
                .param("dpy_uriage_ymd", "20230201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.nohin_inf.length()").value(2))
                .andExpect(jsonPath("$.nohin_inf[0].uu_id").value("UUID004")) // 降順なので日付が新しい方
                .andExpect(jsonPath("$.nohin_inf[0].himozuke_kekka").value("結合済"))

                .andExpect(jsonPath("$.nohin_inf[1].uu_id").value("UUID003"));
    }

    @Test
    @DisplayName("異常系: 該当データが0件の場合、404エラーが返る")
    void testPatientConnectionCandidatesInit_success_noData() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ003")
                .param("dpy_bno", "B03")
                .param("dpy_kno_gb", "K03")
                .param("dpy_no", "D03")
                .param("dpy_lno", "L03")
                .param("dpy_ymd", "20230301")
                .param("dpy_uriage_ymd", "20230301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("404")))
                .andExpect(jsonPath("$.nohin_inf").doesNotExist());
    }

    @Test
    @DisplayName("異常系: 必須パラメータ欠損によるバリデーションエラー (400)")
    void testPatientConnectionCandidatesInit_error_validation() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "")) // 空文字
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("400")));
    }

    @Test
    @DisplayName("異常系: 患者IDが存在しない (4001エラー相当)")
    void testPatientConnectionCandidatesInit_error_patientNotFound() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ004")
                .param("dpy_bno", "B04")
                .param("dpy_kno_gb", "K04")
                .param("dpy_no", "D04")
                .param("dpy_lno", "L04")
                .param("dpy_ymd", "20230401")
                .param("dpy_uriage_ymd", "20230401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4001")));
    }

    @Test
    @DisplayName("異常系: 患者ID+得意先コードが存在しない (4002エラー相当)")
    void testPatientConnectionCandidatesInit_error_patientAndTokCodNotFound() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ005")
                .param("dpy_bno", "B05")
                .param("dpy_kno_gb", "K05")
                .param("dpy_no", "D05")
                .param("dpy_lno", "L05")
                .param("dpy_ymd", "20230501")
                .param("dpy_uriage_ymd", "20230501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("4002")));
    }

    @Test
    @DisplayName("異常系: 販売実績データが存在しない (500エラー相当)")
    void testPatientConnectionCandidatesInit_error_salesRecordNotFound() throws Exception {
        mockMvc.perform(get("/api/patient_connection_candidates_init")
                .param("knjjh_id", "KJ006")
                .param("dpy_bno", "B06") // 存在しない伝票番号
                .param("dpy_kno_gb", "K06")
                .param("dpy_no", "D06")
                .param("dpy_lno", "L06")
                .param("dpy_ymd", "20230601")
                .param("dpy_uriage_ymd", "20230601"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is("500")));
    }

    @Test
    @DisplayName("カバレッジ向上: モデルクラスのテスト")
    void testModelClassesForCoverage() {
        // RequestParameter
        PatientConnectionCandidatesInitRequestParameter request = new PatientConnectionCandidatesInitRequestParameter();
        request.setKnjjh_id("a");
        request.setDpy_bno("b");
        request.setDpy_kno_gb("c");
        request.setDpy_no("d");
        request.setDpy_lno("e");
        request.setDpy_ymd("f");
        request.setDpy_uriage_ymd("g");
        request.setTok_cod("h");
        request.setNb_syhcd("i");
        assertEquals("a", request.getKnjjh_id());
        assertEquals("b", request.getDpy_bno());
        assertEquals("c", request.getDpy_kno_gb());
        assertEquals("d", request.getDpy_no());
        assertEquals("e", request.getDpy_lno());
        assertEquals("f", request.getDpy_ymd());
        assertEquals("g", request.getDpy_uriage_ymd());
        assertEquals("h", request.getTok_cod());
        assertEquals("i", request.getNb_syhcd());

        // ResponseBody
        PatientConnectionCandidatesInitResponseBody responseNoArg = new PatientConnectionCandidatesInitResponseBody();
        assertNotNull(responseNoArg);
        PatientConnectionCandidatesInitResponseBody response = new PatientConnectionCandidatesInitResponseBody(
                Collections.emptyList());
        assertNotNull(response.getNohin_inf());
    }
}
