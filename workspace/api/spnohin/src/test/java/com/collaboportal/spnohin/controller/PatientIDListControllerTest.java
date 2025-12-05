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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@Sql("/sql/PatientIDListControllerTest.sql")
class PatientIDListControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String token;

    @BeforeEach
    void setUp() {
        // テスト全体で使用する企画ID "12345" のトークンを生成
        token = generateToken("test-user", 16, "12345");
    }

    @Nested
    @DisplayName("正常系テスト")
    class SuccessTests {

        @Test
        @DisplayName("必須パラメータのみで検索（全件取得）")
        void testGetPatientIDList_WithRequiredParams_ShouldReturnAll() throws Exception {
            // === 正常系ケース1: 必須パラメータのみで検索（全件取得） ===
            // 解説: limitとoffsetのみを指定し、紐づく企画IDの全患者（削除済み含む）が取得できることを確認する。
            //       SQLで投入した107件がヒットし、1ページ目の10件が返却されることを検証する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                    .andExpect(jsonPath("$.all_su", is(107))) // SQLの全件数
                    .andExpect(jsonPath("$.knj_inf", hasSize(10)));
        }

        @Test
        @DisplayName("全パラメータを指定して検索（未削除）")
        void testGetPatientIDList_WithAllParams_ShouldReturnFiltered() throws Exception {
            // === 正常系ケース2: 全パラメータを指定して検索（未削除） ===
            // 解説: 全ての検索条件（患者ID、未削除、登録日範囲）を指定し、該当する1件の患者が正しく取得できることを確認する。
            //       また、レスポンスの各項目（日付フォーマット、性別・削除フラグの文言変換など）が仕様通りであることを網羅的に検証する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("knjjh_id", "1001")
                            .param("knjjh_dlt_fg", "0") // 未削除
                            .param("trk_ymd_stt", "20251001")
                            .param("trk_ymd_end", "20251001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.all_su", is(1)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(1)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("1001")))
                    .andExpect(jsonPath("$.knj_inf[0].trk_ymd", is("2025/10/01"))) // 日付フォーマット確認
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_dlt_fg", is("未削除"))) // 削除フラグの文言確認
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_iryokikan_mei", is("テスト医療機関A")))
                    .andExpect(jsonPath("$.knj_inf[0].shinryoka_mei", is("内科")))
                    .andExpect(jsonPath("$.knj_inf[0].ishi_mei", is("山田太郎")))
                    .andExpect(jsonPath("$.knj_inf[0].pt_id_for_hco", is("HCO-001")))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_initial", is("T.Y")))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_sex", is("男性"))) // 性別の文言確認
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_birthday", is("1980/01/01"))) // 日付フォーマット確認
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_weight", is("60.0")))
                    .andExpect(jsonPath("$.knj_inf[0].toyo_shoho_start_ymd", is("2025/10/10"))) // 日付フォーマット確認
                    .andExpect(jsonPath("$.knj_inf[0].toyo_shoho_su", is("1"))) // APIの実際のレスポンス(文字列)に合わせる
                    .andExpect(jsonPath("$.knj_inf[0].toyo_shoho_ryo", is("100"))); // APIの実際のレスポンス(文字列)に合わせる
        }

        @Test
        @DisplayName("削除済み患者を検索")
        void testGetPatientIDList_DeletedOnly_ShouldReturnDeleted() throws Exception {
            // === 正常系ケース3: 削除済み患者の検索 ===
            // 解説: 削除フラグ=1を指定し、削除済みの患者のみが取得できることを確認する。
            //       SQLで2件の削除済みデータを投入しているため、2件取得できることを期待する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("knjjh_dlt_fg", "1")) // 削除済み
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.all_su", is(2)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(2)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("1003")))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_dlt_fg", is("削除済み")))
                    .andExpect(jsonPath("$.knj_inf[1].knjjh_id", is("1004")))
                    .andExpect(jsonPath("$.knj_inf[1].knjjh_dlt_fg", is("削除済み")));
        }

        @Test
        @DisplayName("ソート順の確認 (登録日DESC, 患者ID ASC)")
        void testGetPatientIDList_SortOrder() throws Exception {
            // === 正常系ケース4: ソート順の確認 (登録日DESC, 患者ID ASC) ===
            // 解説: 登録日が同じデータ('1000', '1001')を持つ患者を検索し、第二ソートキーである患者IDの昇順で結果が返却されることを確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("trk_ymd_stt", "20251001")
                            .param("trk_ymd_end", "20251001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.all_su", is(2)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(2)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("1000"))) // IDが小さい方が先
                    .andExpect(jsonPath("$.knj_inf[1].knjjh_id", is("1001")));
        }

        @Test
        @DisplayName("ページネーションの確認")
        void testGetPatientIDList_Pagination() throws Exception {
            // === 正常系ケース5: ページネーションの確認 ===
            // 解説: 総件数107件に対し、limit=50, offset=51 を指定し、2ページ目（51件目から100件目）のデータが正しく取得できることを確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "50")
                            .param("offset", "51"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                    .andExpect(jsonPath("$.all_su", is(107)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(50)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("1044"))) // 51番目のデータ
                    .andExpect(jsonPath("$.knj_inf[49].knjjh_id", is("1093"))); // 100番目のデータ
        }
    }

    @Nested
    @DisplayName("登録日境界値テスト")
    class DateBoundaryTests {

        @Test
        @DisplayName("期間指定（単日）で境界値を含むデータを取得")
        void testGetPatientIDList_DateBoundary_SameDay() throws Exception {
            // === 正常系ケース6: 登録日境界値（単日） ===
            // 解説: 検索期間を1日に指定した場合に、その日の00:00:00から23:59:59までのデータが正しく取得できることを確認する。
            //       期間外のデータ（前日23:59:59）が含まれないことも確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("trk_ymd_stt", "20251015")
                            .param("trk_ymd_end", "20251015"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.all_su", is(2)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(2)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("3001"))) // 患者ID ASC
                    .andExpect(jsonPath("$.knj_inf[1].knjjh_id", is("3002")));
        }

        @Test
        @DisplayName("期間指定（複数日）で境界値を含むデータを取得")
        void testGetPatientIDList_DateBoundary_MultiDay() throws Exception {
            // === 正常系ケース7: 登録日境界値（複数日） ===
            // 解説: 複数日にまたがる期間を指定した場合に、境界となる日付のデータ（00:00:00, 23:59:59）を含め、対象期間のデータが正しく取得できることを確認する。
            //       期間外のデータ（前日23:59:59や翌日00:00:00）が含まれないことも確認する。
            //       ソート順（登録日DESC、患者ID ASC）が正しく適用されていることも検証する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("trk_ymd_stt", "20251015")
                            .param("trk_ymd_end", "20251016"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.all_su", is(4)))
                    .andExpect(jsonPath("$.knj_inf", hasSize(4)))
                    .andExpect(jsonPath("$.knj_inf[0].knjjh_id", is("3003"))) // 登録日 DESC -> 同じ日付内では患者ID ASC
                    .andExpect(jsonPath("$.knj_inf[1].knjjh_id", is("3004")))
                    .andExpect(jsonPath("$.knj_inf[2].knjjh_id", is("3001")))
                    .andExpect(jsonPath("$.knj_inf[3].knjjh_id", is("3002")));
        }
    }

    @Nested
    @DisplayName("異常系テスト")
    class ErrorTests {

        @Test
        @DisplayName("バリデーションエラー（必須パラメータ不足）")
        void testGetPatientIDList_MissingRequiredParam_ShouldReturnBadRequest() throws Exception {
            // === 異常系ケース1: バリデーションエラー（必須パラメータ不足） ===
            // 解説: 必須パラメータである offset が欠けているリクエストを送信し、バリデーションエラー（400 Bad Request相当）となることを確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")) // offsetがない
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("バリデーションエラー（不正なフォーマット）")
        void testGetPatientIDList_InvalidFormat_ShouldReturnBadRequest() throws Exception {
            // === 異常系ケース2: バリデーションエラー（不正なフォーマット） ===
            // 解説: パラメータのフォーマットが不正なリクエストを送信し、バリデーションエラー（400 Bad Request相当）となることを確認する。

            // 副ケース2-1: knjjh_dlt_fg に数字以外の値を設定
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("knjjh_dlt_fg", "a"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));

            // 副ケース2-2: trk_ymd_stt に不正な日付フォーマットを設定
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("trk_ymd_stt", "2025/10/01"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("検索結果0件")
        void testGetPatientIDList_NoResults_ShouldReturnNotFound() throws Exception {
            // === 異常系ケース3: 検索結果0件 ===
            // 解説: データベースに存在しない患者IDで検索し、検索結果が0件（404 Not Found相当）となることを確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("knjjh_id", "99999999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("企画IDの不一致")
        void testGetPatientIDList_MismatchedProjectId_ShouldReturnNotFound() throws Exception {
            // === 異常系ケース4: 企画IDの不一致 ===
            // 解説: JWTの企画IDと紐づかないデータを検索しようとした場合に、検索結果が0件（404 Not Found相当）となることを確認する。
            String mismatchedToken = generateToken("test-user", 16, "99999"); // 別の企画IDでトークンを生成

            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", mismatchedToken)) // 企画IDが違うトークンを使用
                            .param("limit", "10")
                            .param("offset", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }

        @Test
        @DisplayName("不正な日付範囲（開始 > 終了）は検索結果0件")
        void testGetPatientIDList_InvalidDateRange_ShouldReturnNotFound() throws Exception {
            // === 異常系ケース5: 不正な日付範囲（開始 > 終了） ===
            // 解説: 登録日（開始）が登録日（終了）より後の日付になっているリクエストを送信し、検索結果が0件（404 Not Found相当）となることを確認する。
            mockMvc.perform(get("/api/patientID_search")
                            .cookie(new Cookie("AuthToken", token))
                            .param("limit", "10")
                            .param("offset", "1")
                            .param("trk_ymd_stt", "20251002")
                            .param("trk_ymd_end", "20251001")) // stt > end
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                    .andExpect(jsonPath("$.err_level", is("W")));
        }
    }
}
