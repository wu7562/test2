package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

@Transactional
@Sql("/sql/PatientIDDetailControllerTest.sql")
class PatientIDDetailControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String token;
    private String wrongToken;

    @BeforeEach
    void setUp() {
        // テスト全体で使用するトークンを生成
        token = generateToken("test-user", 16, "12345");
        wrongToken = generateToken("test-user", 16, "99999");
    }

    @Nested
    @DisplayName("正常系テスト")
    class SuccessTests {

        @Test
        @DisplayName("正常系ケース1: 必須パラメータで検索し、患者詳細が1件取得できること")
        void testGetPatientIDDetail_Success() throws Exception {
            // === 正常系ケース1: 必須パラメータで検索し、患者詳細が1件取得できること ===
            // 解説: 正しい企画IDと患者IDを指定し、該当する患者の詳細情報がすべて正しく取得できることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", token))
                            .param("knjjh_id", "2001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                    .andExpect(jsonPath("$.knjjh_id", is("2001")))
                    .andExpect(jsonPath("$.knjjh_iryokikan_mei", is("テスト医療機関XYZ")))
                    .andExpect(jsonPath("$.knjjh_iryokikan_dcf", is("DCF123456")))
                    .andExpect(jsonPath("$.shinryoka_mei", is("循環器内科")))
                    .andExpect(jsonPath("$.ishi_mei", is("医師A")))
                    .andExpect(jsonPath("$.pt_id_for_hco", is("HCO-XYZ-001")))
                    .andExpect(jsonPath("$.knjjh_initial", is("K.T")))
                    .andExpect(jsonPath("$.knjjh_sex", is("1")))
                    .andExpect(jsonPath("$.knjjh_birthday", is("19850401")))
                    .andExpect(jsonPath("$.knjjh_weight", is("75.5")))
                    .andExpect(jsonPath("$.kensa_1_mei", is("検査1")))
                    .andExpect(jsonPath("$.kensa_1_umu", is("1")))
                    .andExpect(jsonPath("$.kensa_2_mei", is("検査2")))
                    .andExpect(jsonPath("$.kensa_2_umu", is("0")))
                    .andExpect(jsonPath("$.sesshuzumi_wakuchin_mei", is("ワクチンA")))
                    .andExpect(jsonPath("$.sesshuzumi_wakuchin_umu", is("1")))
                    .andExpect(jsonPath("$.chiryoreki_mei", is("治療歴B")))
                    .andExpect(jsonPath("$.chiryoreki_umu", is("0")))
                    .andExpect(jsonPath("$.toyo_shoho_start_ymd", is("20251101")))
                    .andExpect(jsonPath("$.toyo_shoho_su", is("10")))
                    .andExpect(jsonPath("$.toyo_shoho_ryo", is("20")))
                    .andExpect(jsonPath("$.biko_1", is("備考1の内容")))
                    .andExpect(jsonPath("$.biko_2", is("備考2の内容")))
                    .andExpect(jsonPath("$.biko_3", is("備考3の内容")))
                    .andExpect(jsonPath("$.biko_4", is("備考4の内容")))
                    .andExpect(jsonPath("$.biko_5", is("備考5の内容")));
        }
    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        @Test
        @DisplayName("異常系ケース1: 検索結果0件（必須パラメータ不足）")
        void testGetPatientIDDetail_Error_MissingRequiredParam() throws Exception {
            // === 異常系ケース1: 検索結果0件（必須パラメータ不足） ===
            // 解説: 必須パラメータである knjjh_id をリクエストに含めずにAPIを呼び出す。
            //       プロジェクトの共通エラーハンドリングに基づき、404 Not Found 相当のエラーが返却されることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", token))) // knjjh_id を指定しない
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("異常系ケース2: 検索結果0件（患者IDが空文字）")
        void testGetPatientIDDetail_Error_EmptyPatientId() throws Exception {
            // === 異常系ケース2: 検索結果0件（患者IDが空文字） ===
            // 解説: 患者IDとして空文字 "" を指定して検索を行う。
            //       DBに該当データが存在しないため、結果として 404 Not Found 相当のエラーが返却されることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", token))
                            .param("knjjh_id", ""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("異常系ケース3: 検索結果0件（患者IDが長すぎる）")
        void testGetPatientIDDetail_Error_TooLongPatientId() throws Exception {
            // === 異常系ケース3: 検索結果0件（患者IDが長すぎる） ===
            // 解説: データベースの定義（nvarchar(20)）を超える長さの患者IDを指定して検索を行う。
            //       DBに該当データが存在しないため、結果として 404 Not Found 相当のエラーが返却されることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", token))
                            .param("knjjh_id", "123456789012345678901")) // 21文字
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("異常系ケース4: 検索結果0件（存在しない患者ID）")
        void testGetPatientIDDetail_Error_NotFound() throws Exception {
            // === 異常系ケース4: 検索結果0件（存在しない患者ID） ===
            // 解説: データベースに存在しない患者ID（例: "9999"）を指定して検索を行う。
            //       該当データが存在しないため、404 Not Found 相当のエラーが返却されることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", token))
                            .param("knjjh_id", "9999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("異常系ケース5: 権限エラー（別企画ID）")
        void testGetPatientIDDetail_Error_WrongProject() throws Exception {
            // === 異常系ケース5: 権限エラー（別企画ID） ===
            // 解説: テスト対象の患者（企画ID 12345）に対し、異なる企画ID（99999）を持つJWTトークンを使用してAPIを呼び出す。
            //       認可された企画IDではないため、データが存在しない場合と同様に 404 Not Found 相当のエラーが返却されることを確認する。
            mockMvc.perform(get("/api/patientID_init")
                            .cookie(new Cookie("AuthToken", wrongToken))
                            .param("knjjh_id", "2001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }
    }
}