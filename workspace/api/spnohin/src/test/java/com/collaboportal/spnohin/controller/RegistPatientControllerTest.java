package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.model.RegistPatientRequestParameter;
import com.collaboportal.spnohin.repository.RegistPatientMapper;
import com.collaboportal.spnohin.test.BaseControllerTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/RegistPatientControllerTest.sql")
class RegistPatientControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private RegistPatientMapper registPatientMapper;

    private String token;
    private final String userId = "test-user-id";
    private final String kikakuId = "12345";

    @BeforeEach
    void setUp() {
        // テスト全体で使用するトークンを生成
        token = generateToken(userId, 16, kikakuId);
    }

    @AfterEach
    void tearDown() {
        // 各テストの後にSpyBeanの状態をリセットし、他のテストに影響を与えないようにする
        Mockito.reset(registPatientMapper);
    }

    @Nested
    @DisplayName("正常系テスト")
    class SuccessTests {

        @Test
        @DisplayName("必須項目のみを指定した場合、登録が成功すること")
        void testRegistPatient_Success_RequiredOnly() throws Exception {
            // === 正常系ケース1: 必須項目のみでの登録 ===
            // 解説: 必須項目である患者IDのみを指定してAPIを呼び出し、レコードが正しく登録されることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            final String patientId = "P-REQUIRED-ONLY";
            requestBody.put("knjjh_id", patientId);

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの登録結果を確認
            Map<String, Object> result = jdbcTemplate.queryForMap(
                    "SELECT * FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = ?", patientId);

            assertThat(result.get("I_KNJJH_ID")).isEqualTo(patientId);
            assertThat(result.get("I_KIKAKU_ID").toString()).isEqualTo(kikakuId);
            assertThat(result.get("I_TRK_ID")).isEqualTo(userId);
            assertThat(result.get("I_KSN_ID")).isEqualTo(userId);
            assertThat(result.get("I_TRK_YMD")).isNotNull();
            assertThat(result.get("I_KSN_YMD")).isNotNull();
            assertThat(result.get("I_KNJJH_DLT_YMD")).isNull();
        }

        @Test
        @DisplayName("全項目を指定した場合、登録が成功すること")
        void testRegistPatient_Success_AllParams() throws Exception {
            // === 正常系ケース2: 全項目を指定しての登録 ===
            // 解説: 全てのパラメータを指定してAPIを呼び出し、レコードが正しく登録されることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            final String patientId = "P-ALL-PARAMS";
            requestBody.put("knjjh_id", patientId);
            requestBody.put("knjjh_iryokikan_mei", "テスト医療機関");
            requestBody.put("knjjh_iryokikan_dcf", "DCF123456");
            requestBody.put("shinryoka_mei", "テスト診療科");
            requestBody.put("ishi_mei", "テスト医師");
            requestBody.put("pt_id_for_hco", "PTID998877");
            requestBody.put("knjjh_initial", "T.Y");
            requestBody.put("knjjh_sex", 2); // 女性
            requestBody.put("knjjh_birthday", "19850401");
            requestBody.put("knjjh_weight", 55.5);
            requestBody.put("kensa_1_mei", "検査1");
            requestBody.put("kensa_1_umu", 1);
            requestBody.put("kensa_2_mei", "検査2");
            requestBody.put("kensa_2_umu", 0);
            requestBody.put("sesshuzumi_wakuchin_mei", "ワクチン1");
            requestBody.put("sesshuzumi_wakuchin_umu", 1);
            requestBody.put("chiryoreki_mei", "治療歴1");
            requestBody.put("chiryoreki_umu", 1);
            requestBody.put("toyo_shoho_start_ymd", "20251101");
            requestBody.put("toyo_shoho_su", 10);
            requestBody.put("toyo_shoho_ryo", 20);
            requestBody.put("biko_1", "備考1");
            requestBody.put("biko_2", "備考2");
            requestBody.put("biko_3", "備考3");
            requestBody.put("biko_4", "備考4");
            requestBody.put("biko_5", "備考5");


            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの登録結果を確認
            Map<String, Object> result = jdbcTemplate.queryForMap(
                    "SELECT * FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = ?", patientId);

            assertThat(result.get("I_KNJJH_ID")).isEqualTo(patientId);
            assertThat(result.get("I_KIKAKU_ID").toString()).isEqualTo(kikakuId);
            assertThat(result.get("I_KNJJH_IRYOKIKAN_MEI")).isEqualTo("テスト医療機関");
            assertThat(result.get("I_KNJJH_IRYOKIKAN_DCF")).isEqualTo("DCF123456");
            assertThat(result.get("I_SHINRYOKA_MEI")).isEqualTo("テスト診療科");
            assertThat(result.get("I_ISHI_MEI")).isEqualTo("テスト医師");
            assertThat(result.get("I_PT_ID_FOR_HCO")).isEqualTo("PTID998877");
            assertThat(result.get("I_KNJJH_INITIAL")).isEqualTo("T.Y");
            assertThat(result.get("I_KNJJH_SEX")).isEqualTo("2");
            assertThat(result.get("I_KNJJH_BIRTHDAY")).isEqualTo("19850401");
            assertThat(((BigDecimal) result.get("I_KNJJH_WEIGHT")).doubleValue()).isEqualTo(55.5);
            assertThat(result.get("I_KENSA_1_MEI")).isEqualTo("検査1");
            assertThat(result.get("I_KENSA_1_UMU")).isEqualTo("1");
            assertThat(result.get("I_KENSA_2_MEI")).isEqualTo("検査2");
            assertThat(result.get("I_KENSA_2_UMU")).isEqualTo("0");
            assertThat(result.get("I_SESSHUZUMI_WAKUCHIN_MEI")).isEqualTo("ワクチン1");
            assertThat(result.get("I_SESSHUZUMI_WAKUCHIN_UMU")).isEqualTo("1");
            assertThat(result.get("I_CHIRYOREKI_MEI")).isEqualTo("治療歴1");
            assertThat(result.get("I_CHIRYOREKI_UMU")).isEqualTo("1");
            assertThat(result.get("I_TOYO_SHOHO_START_YMD")).isEqualTo("20251101");
            assertThat(result.get("I_TOYO_SHOHO_SU")).isEqualTo(10);
            assertThat(result.get("I_TOYO_SHOHO_RYO")).isEqualTo(20);
            assertThat(result.get("I_BIKO_1")).isEqualTo("備考1");
            assertThat(result.get("I_BIKO_2")).isEqualTo("備考2");
            assertThat(result.get("I_BIKO_3")).isEqualTo("備考3");
            assertThat(result.get("I_BIKO_4")).isEqualTo("備考4");
            assertThat(result.get("I_BIKO_5")).isEqualTo("備考5");
            assertThat(result.get("I_TRK_ID")).isEqualTo(userId);
            assertThat(result.get("I_KSN_ID")).isEqualTo(userId);
            assertThat(result.get("I_TRK_YMD")).isNotNull();
            assertThat(result.get("I_KSN_YMD")).isNotNull();
            assertThat(result.get("I_KNJJH_DLT_YMD")).isNull();
        }

        @Test
        @DisplayName("同一患者IDでも企画IDが異なれば登録が成功すること")
        void testRegistPatient_Success_SamePatientId_DifferentKikakuId() throws Exception {
            // === 正常系ケース3: 同一患者ID、別企画IDでの登録 ===
            // 解説: 既に存在する患者ID(`P-DUPLICATE`)だが、トークンに含まれる企画IDが異なるため、
            //      主キー制約に違反せず、正常に登録されることを確認する。
            final String patientId = "P-DUPLICATE"; // SQLでkikakuId=12345で登録済み
            final String newKikakuId = "67890";
            String anotherToken = generateToken(userId, 16, newKikakuId);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", patientId);
            requestBody.put("knjjh_iryokikan_mei", "別企画の医療機関");


            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", anotherToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)));

            // DBの登録結果を確認
            // 2件のレコードが登録されていることを確認
            int count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = ?", Integer.class, patientId);
            assertThat(count).isEqualTo(2);

            // 新しく登録されたレコードの内容を確認
            Map<String, Object> result = jdbcTemplate.queryForMap(
                    "SELECT * FROM kanja_id.KANJA_JOHO WHERE I_KNJJH_ID = ? AND I_KIKAKU_ID = ?", patientId, newKikakuId);

            assertThat(result.get("I_KNJJH_ID")).isEqualTo(patientId);
            assertThat(result.get("I_KIKAKU_ID").toString()).isEqualTo(newKikakuId);
            assertThat(result.get("I_KNJJH_IRYOKIKAN_MEI")).isEqualTo("別企画の医療機関");
            assertThat(result.get("I_TRK_ID")).isEqualTo(userId);
            assertThat(result.get("I_KSN_ID")).isEqualTo(userId);
            assertThat(result.get("I_TRK_YMD")).isNotNull();
            assertThat(result.get("I_KSN_YMD")).isNotNull();
            assertThat(result.get("I_KNJJH_DLT_YMD")).isNull();
        }
    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        @Test
        @DisplayName("必須パラメータ(knjjh_id)が未指定の場合、バリデーションエラーが返ること")
        void testRegistPatient_Error_MissingRequiredParam() throws Exception {
            // === 異常系ケース1: 必須パラメータ不足 ===
            // 解説: 必須パラメータ`knjjh_id`をリクエストに含めない。バリデーションエラーとなり、ボディ内で400エラーが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_iryokikan_mei", "医療機関名のみ");

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("既に存在する患者IDを指定した場合、重複エラーが返ること")
        void testRegistPatient_Error_DuplicatePatientId() throws Exception {
            // === 異常系ケース2: 患者IDの重複 ===
            // 解説: 既にデータベースに存在する患者IDを指定する。Service層で重複が検知され、ボディ内で409エラーが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-DUPLICATE"); // SQLで登録済みのID

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.CONFLICT.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("不正なフォーマットのパラメータを指定した場合、バリデーションエラーが返ること")
        void testRegistPatient_Error_InvalidFormat() throws Exception {
            // === 異常系ケース3: パラメータのフォーマット不正 ===
            // 解説: `knjjh_birthday`に不正な日付フォーマットを指定する。バリデーションエラーとなり、ボディ内で400エラーが返ることを確認する。
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-INVALID-FORMAT");
            requestBody.put("knjjh_birthday", "2025/01/01"); // YYYYMMDD形式ではない

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("DB登録が0件だった場合、サーバーエラーが返ること")
        void testRegistPatient_Error_InsertFailure_ReturnsBody500() throws Exception {
            // === 異常系ケース4: DB登録失敗（0件更新） ===
            // 解説: @SpyBeanを利用してMapperの振る舞いを操作。重複チェックはパスするが、
            // 登録処理(registPatient)が0件を返すように設定し、Service層で例外がスローされ、
            // ボディ内で500エラーが返ることを確認する。

            // 準備: Mapperの戻り値を設定
            // registPatientは0を返し、登録失敗と判断させる
            Mockito.doReturn(0).when(registPatientMapper).registPatient(any(RegistPatientRequestParameter.class));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-INSERT-FAIL");

            // 実行および検証
            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))))
                    .andExpect(jsonPath("$.err_level", is("E")));
        }

        @Test
        @DisplayName("企画の有効期限が過去の場合、エラーが返ること")
        void testRegistPatient_Error_KikakuExpired_Past() throws Exception {
            // === 異常系ケース5: 企画の有効期限切れ（過去） ===
            // 解説: 有効期限が過去に設定されている企画IDを含むトークンでAPIを呼び出す。
            //      Service層で有効期限切れが検知され、ボディ内で4043エラーが返ることを確認する。
            String expiredToken = generateToken(userId, 16, "10001"); // 期限切れ（過去）の企画ID
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-EXPIRED-PAST");

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", expiredToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("4043")))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("企画の有効期間が未来の場合、エラーが返ること")
        void testRegistPatient_Error_KikakuExpired_Future() throws Exception {
            // === 異常系ケース6: 企画の有効期間外（未来） ===
            // 解説: 有効期間が未来に設定されている企画IDを含むトークンでAPIを呼び出す。
            //      Service層で有効期間外と判断され、ボディ内で4043エラーが返ることを確認する。
            String futureToken = generateToken(userId, 16, "10002"); // 有効期間（未来）の企画ID
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("knjjh_id", "P-EXPIRED-FUTURE");

            mockMvc.perform(post("/api/patientID_register")
                            .cookie(new Cookie("AuthToken", futureToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is("4043")))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }
    }
}
