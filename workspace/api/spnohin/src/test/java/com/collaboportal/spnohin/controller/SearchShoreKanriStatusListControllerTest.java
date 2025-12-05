package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.test.BaseControllerTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <h1>状況一覧検索API (SearchShoreKanriStatusListController) のテストクラス</h1>
 *
 * <h2>テストの構成方針</h2>
 * <ul>
 *     <li>
 *         <b>テストの意図の明確化:</b>
 *         {@link DisplayName}には、「【分類】【観点】条件 → 期待結果」の形式で、各テストの目的を具体的に記述しています。<br>
 *         特に、複雑なSQLロジック（JOIN, CASE, UNION, アクセス制御など）を検証するテストでは、
 *         その背景や検証ポイントをJavadocやコメントで補足しています。
 *     </li>
 * </ul>
 *
 * <h2>注意事項</h2>
 * <ul>
 *     <li>SQL内で `ORDER BY (SELECT 0)` を使用しているため、検索結果の順序は保証されません。</li>
 *     <li>そのため、本テストではレコードの順序に依存しないアサーション（{@code containsInAnyOrder}など）を使用しています。</li>
 * </ul>
 */
@Transactional
@Sql("/sql/SearchShoreKanriStatusListControllerTest.sql")
public class SearchShoreKanriStatusListControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String TARGET_URL = "/api/shoreKanriStatusList_search";

    private String generalUserToken;
    private String hqUserToken;

    @BeforeEach
    public void setUp() {
        // 一般権限ユーザー (role=0)
        this.generalUserToken = generateToken("user", 0);
        // 本部権限ユーザー (role=1)
        this.hqUserToken = generateToken("user-hq", 1);
    }

    // =================================================================================================
    // 正常系テスト
    // =================================================================================================

    @Test
    @DisplayName("【正常系】[検索] 検索条件なし → アクセス可能な全件(14件)が返される")
    public void test01_searchWithNoFilter_shouldReturnAllVisibleData() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(14)))
                .andExpect(jsonPath("$.status_list.length()", is(10)));
    }

    @Test
    @DisplayName("【正常系】[絞込] 状態(患者ID)で絞り込む → 正しいデータ群が返される")
    public void test02_searchByPatientIdStatus() throws Exception {
        // [状態(患者ID) = 1 (入力済)]: 販売実績と紐付いているデータ (5件)
        // SQLデータ: PATTERN-07, 08, 95, 15, 16
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("sts_knjjh_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(5)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", containsInAnyOrder("PATTERN-07", "PATTERN-08", "PATTERN-95", "PATTERN-15", "PATTERN-16")));

        // [状態(患者ID) = 0 (未入力)]: 患者と紐付かない販売実績のみ (1件)
        // SQLデータ: 販売実績のみの PATTERN-06(knjjh_id=null)
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("sts_knjjh_id", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", containsInAnyOrder(
                        is(nullValue())
                )));
    }

    @Test
    @DisplayName("【正常系】[絞込] 状態(症例入力)で絞り込む → 正しいデータ群が返される")
    public void test03_searchByCaseStatus() throws Exception {
        // [状態(症例入力) = 1 (入力済)]: 症例情報(TR_SP_HIS)と紐付いているデータ (2件)
        // SQLデータ: PATTERN-08, 16
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("sts_shore_nyuryoku", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(2)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", containsInAnyOrder("PATTERN-08", "PATTERN-16")));

        // [状態(症例入力) = 0 (未入力)]: 症例情報と紐付いていないデータ (12件)
        // SQLデータ: PATTERN-01, 02, 03, 04, 05, 07, 15, 95, 96, 97, 99 と、販売実績のみの PATTERN-06(knjjh_id=null)
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "100").param("offset", "1")
                        .param("sts_shore_nyuryoku", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(12)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", containsInAnyOrder(
                        "PATTERN-01", "PATTERN-02", "PATTERN-03", "PATTERN-04", "PATTERN-05", "PATTERN-07", "PATTERN-15", "PATTERN-95", "PATTERN-96" , "PATTERN-97", "PATTERN-99", null
                )));
    }

    @Test
    @DisplayName("【正常系】[検索] 全ての検索条件を指定 → 該当する1件(PATTERN-08)が返される")
    public void test04_searchWithAllFilters_shouldReturnOne() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("ksh_cod", "555")
                        .param("egb_cod", "666")
                        .param("stn_cod", "777")
                        .param("ka_cod", "888")
                        .param("sts_knjjh_id", "1")
                        .param("sts_shore_nyuryoku", "1")
                        .param("kkk_id", "200")
                        .param("knjjh_id", "PATTERN-08")
                        .param("urg_ymd_stt", "20251023")
                        .param("urg_ymd_end", "20251023"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-08")));
    }

    @Test
    @DisplayName("【正常系】[Paging] 2ページ目のデータを5件取得 → 正しく5件返される")
    public void test05_pagination_shouldReturnSecondPage() throws Exception {
        // 全14件のデータに対し、limit=5, offset=6 を指定 -> 6件目から5件が返る
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "5").param("offset", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(14)))
                .andExpect(jsonPath("$.status_list.length()", is(5)));
    }

    @Test
    @DisplayName("【正常系】[境界値] 売上日の境界値で検索 → 期間内に含まれるデータのみ返される")
    public void test07_searchByDateBoundary_shouldReturnCorrectly() throws Exception {
        // PATTERN-08の売上日は '20251023'
        // 開始日 '20251023' で検索 -> 取得できる
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08")
                        .param("urg_ymd_stt", "20251023"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)));

        // 終了日 '20251023' で検索 -> 取得できる
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08")
                        .param("urg_ymd_end", "20251023"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)));

        // 開始日が売上日より後 ('20251024') -> 取得できない
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08")
                        .param("urg_ymd_stt", "20251024"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));

        // 終了日が売上日より前 ('20251022') -> 取得できない
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08")
                        .param("urg_ymd_end", "20251022"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    // =================================================================================================
    // 権限テスト
    // =================================================================================================

    @Test
    @DisplayName("【正常系】[権限][本部権限] 本部権限ユーザー → 患者情報がマスキングされずに返される")
    public void test11_authByHeadquartersRole_shouldReturnUnmaskedPatientInfo() throws Exception {
        // 本部権限(role=1)の場合、CASE式により患者イニシャル(knjjh_initial)がそのまま返されることを確認
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", hqUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_initial", is("P8")));
    }

    @Test
    @DisplayName("【正常系】[権限][一般権限] 一般権限ユーザー → 患者情報がマスキング(null)されて返される")
    public void test12_authByGeneralRole_shouldReturnMaskedPatientInfo() throws Exception {
        // 一般権限(role=0)の場合、CASE式により患者イニシャル(knjjh_initial)がNULLで返されることを確認
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_initial", is(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[権限][アクセス制御] check_accessible()が0を返す → レコードが除外される")
    public void test14_checkAccessible_returnsZero_shouldExcludeRecord() throws Exception {
        // メインのSQLファイルで、check_accessible が 'T-DENY' の場合に0を返すようにモック化されている。
        // PATTERN-14 は得意先コード 'T-DENY' を持つため、このテストで検索しても取得できない(404)ことを確認する。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    // =================================================================================================
    // 異常系テスト
    // =================================================================================================

    @Test
    @DisplayName("【異常系】[必須パラメータ] limitが欠落 → 400 Bad Request")
    public void test21_missingRequiredParam() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("offset", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }

    @Test
    @DisplayName("【異常系】[型不正] 日付パラメータのフォーマットが不正 → 400 Bad Request")
    public void test22_invalidParamFormat() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("urg_ymd_stt", "invalid-date"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
    }

    @Test
    @DisplayName("【異常系】[0件] 検索結果が0件 → 404 Not Found")
    public void test23_noResultsFound() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "NON_EXISTENT_ID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    @Test
    @DisplayName("【異常系】[0件] 不一致の会社No.で検索 → 404 Not Found")
    public void test06_searchWithMismatchedOrgCode_shouldReturnZero() throws Exception {
        // PATTERN-08は会社No.'555'等に紐づくが、'111'で検索するため結果が0件になることを確認
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("ksh_cod", "111") // 不一致の会社No.
                        .param("knjjh_id", "PATTERN-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    @Test
    @DisplayName("【異常系】[0件] 不一致の企画IDを指定 → 404 Not Found")
    public void test27_searchWithMismatchedKkkId_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("kkk_id", "999")) // 存在しない企画ID
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    // =================================================================================================
    // 仕様網羅テスト (SQLロジック検証)
    // =================================================================================================

    @Test
    @DisplayName("【正常系】[仕様網羅][JOIN] 患者情報のみ(PATTERN-01) → 他テーブル由来の項目がNULLになる")
    public void test98_validateNullFieldsForPartialData_Pattern01() throws Exception {
        // PATTERN-01は患者情報(KANJA_JOHO)のみ存在するデータ。
        // LEFT JOINされる他テーブルの項目が正しくNULLまたはデフォルト値になることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", hqUserToken)) // マスキングされないように本部権限
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list.length()", is(1)))

                // 患者情報が存在すること
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-01")))
                .andExpect(jsonPath("$.status_list[0].knjjh_initial", is("P1")))

                // 納品可否判断情報(TR_SP_CHUMON)由来の項目がNULLであること
                .andExpect(jsonPath("$.status_list[0].nohin_kahi_nyuryoku_status", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].kibo_nohin_ymd", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].toyo_vial_count", is(nullValue())))

                // 販売実績(TR_SP_HANBAI_JISSEKI_INF)由来の項目がNULLまたはデフォルト値であること
                .andExpect(jsonPath("$.status_list[0].uriage_ymd", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].knjjh_id_nyuryoku_status", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].dpy_no", is(nullValue())))

                // 症例情報(TR_SP_HIS)由来の項目がNULLまたはデフォルト値であること
                .andExpect(jsonPath("$.status_list[0].spnohin_his_status", is("なし")))
                .andExpect(jsonPath("$.status_list[0].shoho_cnt", is(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][JOIN] 多段LEFT JOIN(PATTERN-96) → 中間テーブルの結合に失敗してもレコードは残る")
    public void test96_chainedLeftJoin_shouldPropagateNulls() throws Exception {
        // PATTERN-96 は得意先マスタ(MS_AMTDT_TOK_01)に存在しない得意先コード 'TOK999' を持つ。
        // このため、得意先マスタ→社員マスタへのJOINは失敗するが、LEFT JOINなので元のレコードは残ることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-96"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-96")));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][JOIN] LEFT JOIN(PATTERN-97) → マスタに存在しないコードを持つレコードも除外されない")
    public void test97_leftJoinFilter_shouldIncludeRecordsWhenNotMatched() throws Exception {
        // PATTERN-97 は性別マスタ(MS_SYS_PRAM)に存在しない性別コード '9' を持つ。
        // 性別マスタとはLEFT JOINしているため、このレコードは検索結果から除外されないことを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-97"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-97")))
                .andExpect(jsonPath("$.status_list[0].knjjh_sex", is(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][SubQuery] 分納(PATTERN-95) → 複数の販売実績の数量が正しく合計される")
    public void test10_sumSalesTotal_forSplitDelivery() throws Exception {
        // PATTERN-95 は2つの販売実績レコード(数量5と10)を持つ。
        // サブクエリ内で数量が正しく合計(SUM)され、'15'が返されることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-95"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-95")))
                .andExpect(jsonPath("$.status_list[0].uriage_num", is("15")));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][CASE] 分納(PATTERN-95) → 複数伝票のため伝票番号(dpy_no)がNULLになる")
    public void test18_splitDelivery_shouldNullifyDpyNo() throws Exception {
        // PATTERN-95 は2伝票に分納されている。
        // CASE式により、複数伝票の場合は伝票番号がNULLになることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", hqUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-95"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status_list[0].dpy_no", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].dpy_lno", is(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][CASE] 得意先コード(PATTERN-15) → 販売実績がある場合、販売実績側が優先される")
    public void test15_caseWhenSalesExist_tokCodFromSalesTotal() throws Exception {
        // PATTERN-15 は納品可否情報(TOK15A)と販売実績(TOK15B)で得意先コードが異なる。
        // CASE式により販売実績側 'TOK15B' が優先されることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].tok_cod", is("TOK15B ")));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][CASE] 不明ステータス(PATTERN-16) → ビット演算が正しく評価され「不明あり」が返る")
    public void test16_caseFumeStatus_shouldBeFumeiAri() throws Exception {
        // PATTERN-16 は FUME_STATUS=11 (バイナリで1011)。
        // ビット演算( & )を用いたCASE式が正しく評価され、該当の「不明」フラグがONになることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].shoho_ymd_fumei", is("不明あり")))
                .andExpect(jsonPath("$.status_list[0].toyo_ymd_fumei", is("不明あり")))
                .andExpect(jsonPath("$.status_list[0].next_toyo_ymd_fumei", is("不明あり")));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][UNION] 患者未入力(sts_knjjh_id=0)で検索 → 販売実績のみのレコード(knjjh_id=null)が含まれる")
    public void test19_union_salesOnly_isIncluded() throws Exception {
        // sts_knjjh_id=0 の場合、メインクエリに加えて、患者と紐付かない販売実績がUNIONで追加される。
        // その結果として、knjjh_idがnullのレコードが含まれることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "100").param("offset", "1")
                        .param("sts_knjjh_id", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list.length()", is(1)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", hasItem(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][UNION] 日付フィルタ → UNIONで追加される販売実績のみレコードにも適用される")
    public void test20_dateFilter_appliesToUnion() throws Exception {
        // PATTERN-06(販売実績のみ)の売上日(2025/10/20)で検索。
        // WHERE句の条件がUNION句にも正しく適用され、該当レコードのみが取得できることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("urg_ymd_stt", "20251020")
                        .param("urg_ymd_end", "20251020")
                        .param("sts_knjjh_id", "0")) // UNION が有効になる条件
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list[0].uriage_ymd", is("2025/10/20")));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][UNION] 状態フィルタなし → 販売実績のみレコード(knjjh_id=null)が含まれる")
    public void test24_union_included_whenStsKnjjhIdIsNull() throws Exception {
        // 状態(患者ID)の指定がない場合でも、UNION句(患者未連携の販売実績)が結果に含まれることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "100").param("offset", "1")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(14)))
                .andExpect(jsonPath("$.status_list[*].knjjh_id", hasItem(nullValue())));
    }

    @Test
    @DisplayName("【正常系】[仕様網羅][UNION] 販売実績のみレコード(PATTERN-06) → UNION側の項目が正しく設定されている")
    public void test25_union_salesOnly_fieldsAreCorrect() throws Exception {
        // PATTERN-06 (販売実績のみ) を日付で特定し、UNION側の固定値やマスタ値が正しく設定されているか確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("sts_knjjh_id", "0") // UNIONを有効化
                        .param("urg_ymd_stt", "20251020") // PATTERN-06の売上日
                        .param("urg_ymd_end", "20251020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list.length()", is(1)))
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is(nullValue())))
                .andExpect(jsonPath("$.status_list[0].tok_mei_kahi", is("1")))
                .andExpect(jsonPath("$.status_list[0].seihin_mei", is("テスト製品A")));
    }

    @Test
    @DisplayName("【異常系】[仕様網羅][UNION] 症例入力済(sts_shore_nyuryoku=1)で検索 → 販売実績のみレコードは除外される")
    public void test26_union_excluded_whenShoreNyuryokuIs1() throws Exception {
        // sts_knjjh_id=0(患者未入力) と sts_shore_nyuryoku=1(症例入力済) は両立しない条件。
        // メインクエリもUNIONクエリも結果を返さないため、0件(404 Not Found)となることを確認。
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", generalUserToken))
                        .param("limit", "100").param("offset", "1")
                        .param("sts_knjjh_id", "0")
                        .param("sts_shore_nyuryoku", "1")) // 症例入力済
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
    }

    /**
     * <h3>レスポンス全項目に対する網羅的テスト</h3>
     * <b>目的:</b>
     * <p>全ての関連テーブルにデータが存在する完全なレコード ({@code PATTERN-08}) を使用し、
     * レスポンスとして返される全74項目が、仕様通りに正しくマッピング・フォーマットされていることを保証します。</p>
     */
    @Test
    @DisplayName("【正常系】[仕様網羅][網羅] 全項目(PATTERN-08) → 全74項目が仕様通り返される")
    public void test99_responseAllFields() throws Exception {
        mockMvc.perform(get(TARGET_URL)
                        .cookie(new Cookie("AuthToken", hqUserToken))
                        .param("limit", "10").param("offset", "1")
                        .param("knjjh_id", "PATTERN-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.all_su", is(1)))
                .andExpect(jsonPath("$.status_list.length()", is(1)))

                // --- レスポンス項目（仕様書項番順） ---
                .andExpect(jsonPath("$.status_list[0].torikeshi_sakujo_kahi", is("1"))) // 1: 受注取消/削除リンク可否
                .andExpect(jsonPath("$.status_list[0].knjjh_id", is("PATTERN-08"))) // 2: 患者ID
                .andExpect(jsonPath("$.status_list[0].knjjh_initial", is("P8"))) // 3: 患者イニシャル
                .andExpect(jsonPath("$.status_list[0].knjjh_sex", is("男性"))) // 4: 性別
                .andExpect(jsonPath("$.status_list[0].knjjh_weight", is("65.5"))) // 5: 体重
                .andExpect(jsonPath("$.status_list[0].knjjh_birthday", is("1980/01/01"))) // 6: 生年月日
                .andExpect(jsonPath("$.status_list[0].knjjh_iryokikan_mei", is("テスト医療機関"))) // 7: 医療機関名
                .andExpect(jsonPath("$.status_list[0].knjjh_iryokikan_dcf", is("DCF001"))) // 8: 医療機関DCFコード
                .andExpect(jsonPath("$.status_list[0].pt_id_for_hco", is("HCO-ID-01"))) // 9: 院内識別番号
                .andExpect(jsonPath("$.status_list[0].kensa_1_mei", is("検査1"))) // 10: 検査名①
                .andExpect(jsonPath("$.status_list[0].kensa_1_umu", is("あり"))) // 11: 検査名①有無
                .andExpect(jsonPath("$.status_list[0].kensa_2_mei", is("検査2"))) // 12: 検査名②
                .andExpect(jsonPath("$.status_list[0].kensa_2_umu", is("なし"))) // 13: 検査名②有無
                .andExpect(jsonPath("$.status_list[0].sesshuzumi_wakuchin_mei", is("ワクチンA"))) // 14: 接種済ワクチン
                .andExpect(jsonPath("$.status_list[0].sesshuzumi_wakuchin_umu", is("あり"))) // 15: 接種済ワクチン有無
                .andExpect(jsonPath("$.status_list[0].chiryoreki_mei", is("治療歴B"))) // 16: 治療歴
                .andExpect(jsonPath("$.status_list[0].chiryoreki_umu", is("あり"))) // 17: 治療歴有無
                .andExpect(jsonPath("$.status_list[0].toyo_shoho_start_ymd", is("2025/01/10"))) // 18: 投与(処方)開始予定日
                .andExpect(jsonPath("$.status_list[0].toyo_shoho_su", is("5"))) // 19: 投与(処方)数
                .andExpect(jsonPath("$.status_list[0].toyo_shoho_ryo", is("15"))) // 20: 投与(処方)量
                .andExpect(jsonPath("$.status_list[0].biko_1_knjjh", is("患者備考1"))) // 21: 備考1
                .andExpect(jsonPath("$.status_list[0].biko_2_knjjh", is("患者備考2"))) // 22: 備考2
                .andExpect(jsonPath("$.status_list[0].biko_3_knjjh", is("患者備考3"))) // 23: 備考3
                .andExpect(jsonPath("$.status_list[0].biko_4_knjjh", is("患者備考4"))) // 24: 備考4
                .andExpect(jsonPath("$.status_list[0].biko_5_knjjh", is("患者備考5"))) // 25: 備考5
                .andExpect(jsonPath("$.status_list[0].tok_cod", is("TOK002 "))) // 26: 得意先CD (販売実績側が優先)
                .andExpect(jsonPath("$.status_list[0].tok_ryk_mei_kj", is("別組織得意先                                                "))) // 27: 得意先名
                .andExpect(jsonPath("$.status_list[0].tok_mei_kahi", is("1"))) // 28: 得意先施設名リンク可否
                .andExpect(jsonPath("$.status_list[0].jan_cod", is("2000000000001"))) // 29: JANコード
                .andExpect(jsonPath("$.status_list[0].seihin_mei", is("テスト製品B"))) // 30: 製品名
                .andExpect(jsonPath("$.status_list[0].kikaku_yoryo", is("200mg"))) // 31: 規格/容量
                .andExpect(jsonPath("$.status_list[0].toyo_vial_count", is("10"))) // 32: 数量
                .andExpect(jsonPath("$.status_list[0].dpy_bno", is("B08"))) // 33: 伝票部No.
                .andExpect(jsonPath("$.status_list[0].dpy_kno_gb", is("K08"))) // 34: 伝票課No.(外部)
                .andExpect(jsonPath("$.status_list[0].dpy_no", is("D000008"))) // 35: 伝票No.
                .andExpect(jsonPath("$.status_list[0].dpy_lno", is("01"))) // 36: 伝票行No.
                .andExpect(jsonPath("$.status_list[0].dpy_ymd", is("2025/10/23"))) // 37: 伝票年月日
                .andExpect(jsonPath("$.status_list[0].uriage_ymd", is("2025/10/23"))) // 38: 売上計上年月日
                .andExpect(jsonPath("$.status_list[0].uriage_num", is("10"))) // 39: 売上数量
                .andExpect(jsonPath("$.status_list[0].knjjh_id_nyuryoku_status", is("あり"))) // 40: 患者ID入力ステータス
                .andExpect(jsonPath("$.status_list[0].spnohin_his_status", is("あり"))) // 41: 症例入力ステータス
                .andExpect(jsonPath("$.status_list[0].nohin_kahi_nyuryoku_status", is("納品可"))) // 42: 納品可否入力ステータス
                .andExpect(jsonPath("$.status_list[0].kibo_nohin_ymd", is("2025/10/14"))) // 43: 希望納品日
                .andExpect(jsonPath("$.status_list[0].toyo_yotei_ymd", is("2025/10/15"))) // 44: 投与(処方)予定日
                .andExpect(jsonPath("$.status_list[0].shoho_moto_dcf_cod", is("DCF002"))) // 45: 処方元医療機関DCFコード
                .andExpect(jsonPath("$.status_list[0].shoho_moto_iryokikan_mei", is("処方元医療機関名"))) // 46: 処方元医療機関名
                .andExpect(jsonPath("$.status_list[0].shinryoka_mei", is("処方元診療科"))) // 47: 診療科名
                .andExpect(jsonPath("$.status_list[0].ishi_mei", is("処方元医師"))) // 48: 医師名
                .andExpect(jsonPath("$.status_list[0].endoyuza_shisetsu_mei", is("エンドユーザー施設"))) // 49: エンドユーザー施設名
                .andExpect(jsonPath("$.status_list[0].kahi_handan_kekka_hosoku", is("可否判断補足"))) // 50: 可否判断における補足
                .andExpect(jsonPath("$.status_list[0].shoho_cnt", is("3"))) // 51: 処方回数
                .andExpect(jsonPath("$.status_list[0].shoho_ymd", is("2025/10/19"))) // 52: 処方日
                .andExpect(jsonPath("$.status_list[0].shoho_ymd_fumei", is("不明なし"))) // 53: 処方日不明
                .andExpect(jsonPath("$.status_list[0].shoho_days", is("7"))) // 54: 処方日数
                .andExpect(jsonPath("$.status_list[0].toyo_ymd", is("2025/10/20"))) // 55: 投与日
                .andExpect(jsonPath("$.status_list[0].toyo_ymd_fumei", is("不明なし"))) // 56: 投与日不明
                .andExpect(jsonPath("$.status_list[0].toyo_amt", is("8"))) // 57: 投与(処方)量
                .andExpect(jsonPath("$.status_list[0].next_toyo_ymd", is("2025/11/20"))) // 58: 次回処方予定日
                .andExpect(jsonPath("$.status_list[0].next_toyo_ymd_fumei", is("不明なし"))) // 59: 次回処方予定日不明
                .andExpect(jsonPath("$.status_list[0].mr_rnrk_zku", is("MRへの連絡事項"))) // 60: MRへの連絡
                .andExpect(jsonPath("$.status_list[0].his_nyuryoku_sya", is("別組織担当者"))) // 61: 症例入力者
                .andExpect(jsonPath("$.status_list[0].knjjh_dlt_ymd", is("2025/12/31"))) // 62: 患者情報削除日
                .andExpect(jsonPath("$.status_list[0].nohinkahi_joho_dlt_ymd", is("2025/12/30"))) // 63: 納品可否依頼削除日
                .andExpect(jsonPath("$.status_list[0].biko_1_nohin", is("納品備考1"))) // 64: 備考1
                .andExpect(jsonPath("$.status_list[0].biko_2_nohin", is("納品備考2"))) // 65: 備考2
                .andExpect(jsonPath("$.status_list[0].biko_3_nohin", is("納品備考3"))) // 66: 備考3
                .andExpect(jsonPath("$.status_list[0].biko_4_nohin", is("納品備考4"))) // 67: 備考4
                .andExpect(jsonPath("$.status_list[0].biko_5_nohin", is("納品備考5"))) // 68: 備考5
                .andExpect(jsonPath("$.status_list[0].biko_1_his", is("症例備考1"))) // 69: 備考1
                .andExpect(jsonPath("$.status_list[0].biko_2_his", is("症例備考2"))) // 70: 備考2
                .andExpect(jsonPath("$.status_list[0].biko_3_his", is("症例備考3"))) // 71: 備考3
                .andExpect(jsonPath("$.status_list[0].biko_4_his", is("症例備考4"))) // 72: 備考4
                .andExpect(jsonPath("$.status_list[0].biko_5_his", is("症例備考5"))) // 73: 備考5
                .andExpect(jsonPath("$.status_list[0].nohinkahi_joho_id", is("UUID-08"))); // 74: 納品可否判断情報内部ID
    }
}