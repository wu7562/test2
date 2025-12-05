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
@Sql("/sql/PatientIdSearch_changeControllerTest.sql")
class PatientIdSearch_changeControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 正常系: データが見つかり、ステータスが「二回目以降」となるケース
     * リクエストパラメータに完全に一致する有効なデータがDBに存在する場合のテスト。
     * ステータスが「二回目以降」となり、対象の患者IDが返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: データが見つかり「二回目以降」となるケース")
    void testGetPatientIdSearchChange_statusSecondTime_found() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "1")
                .param("tokui_cod", "TOK001")
                .param("syoho_cod", "DCF001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.status").value("二回目以降"))
                .andExpect(jsonPath("$.kanja_id").value("KJ001"));
    }

    /**
     * 正常系: DBに該当データが存在せず、ステータスが「初回」となるケース
     * DBにテストデータが全く存在しない状態で検索を行った場合のテスト。
     * ステータスが「初回」となり、患者IDが返却されないことを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: データが存在せず「初回」となるケース")
    void testGetPatientIdSearchChange_statusFirstTime_noData() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "NO_DATA")
                .param("kikaku_id", "999")
                .param("tokui_cod", "NO_DATA")
                .param("syoho_cod", "NO_DATA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                .andExpect(jsonPath("$.status").value("初回"))
                .andExpect(jsonPath("$.kanja_id").value(nullValue()));
    }

    /**
     * 正常系: 得意先コードが不一致で「初回」となるケース
     * 得意先コードがDBの値と異なるため、データが見つからない場合のテスト。
     * ステータスが「初回」となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 得意先コード不一致で「初回」となるケース")
    void testGetPatientIdSearchChange_statusFirstTime_wrongTokui() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "1")
                .param("tokui_cod", "WRONG_TOKUI")
                .param("syoho_cod", "DCF001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("初回"));
    }

    /**
     * 正常系: 処方元DCFコードが不一致で「初回」となるケース
     * 処方元DCFコードがDBの値と異なるため、データが見つからない場合のテスト。
     * ステータスが「初回」となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 処方元医療機関DCFコード不一致で「初回」となるケース")
    void testGetPatientIdSearchChange_statusFirstTime_wrongSyoho() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "1")
                .param("tokui_cod", "TOK001")
                .param("syoho_cod", "WRONG_SYOHO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("初回"));
    }

    /**
     * 正常系: 納品可否判断結果が「1」以外で「初回」となるケース
     * 検索条件に一致するデータは存在するが、納品可否判断結果が「1」ではないため、
     * 有効なデータとして扱われず、結果ステータスが「初回」となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 納品可否判断結果が「1」以外で「初回」となるケース")
    void testGetPatientIdSearchChange_statusFirstTime_handanKekkaNot1() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ002")
                .param("kikaku_id", "2")
                .param("tokui_cod", "TOK002")
                .param("syoho_cod", "DCF002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("初回"));
    }

    /**
     * 正常系: 納品可否依頼削除日がIS NULLで「初回」となるケース
     * 検索条件に一致するデータは存在するが、論理削除されているため、
     * 有効なデータとして扱われず、結果ステータスが「初回」となることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 納品可否判断情報が削除済みで「初回」となるケース")
    void testGetPatientIdSearchChange_statusFirstTime_deleted() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ003")
                .param("kikaku_id", "3")
                .param("tokui_cod", "TOK003")
                .param("syoho_cod", "DCF003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("初回"));
    }

    /**
     * 異常系: 400 Bad Requestエラーケース（必須チェック）
     * 必須パラメータが空文字の場合にバリデーションエラーを発生させ、
     * レスポンスボディで返されるエラーコードが400 Bad Requestとなることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: パラメータが空のため400エラー")
    void testGetPatientIdSearch_change_validationError() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "")
                .param("kikaku_id", "1")
                .param("tokui_cod", "100")
                .param("syoho_cod", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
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
    void testGetPatientIdSearchChange_validationError_fullWidthKanjaId() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "ＫＪ００１") // 全角
                .param("kikaku_id", "1")
                .param("tokui_cod", "TOK001")
                .param("syoho_cod", "DCF001"))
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
    void testGetPatientIdSearchChange_validationError_nonNumericKikakuId() throws Exception {
        mockMvc.perform(get("/api/nohin_count_search")
                .param("kanja_id", "KJ001")
                .param("kikaku_id", "a") // 数字以外
                .param("tokui_cod", "TOK001")
                .param("syoho_cod", "DCF001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
    }
}