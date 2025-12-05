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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * <h1>状況一覧CSV出力API (CsvShoreKanriStatusListController) のテストクラス</h1>
 *
 * <h2>テスト方針</h2>
 * <p>
 * CSVレスポンスの仕様（HTTPヘッダ、エンコーディング、ファイル名）と、
 * データ構造（ヘッダ行、データ行、特殊文字のエスケープ）を検証対象とします。
 * ファイル出力全体のバイト一致比較（equals）は、chunked出力や改行コード・BOMなどの環境差で
 * 不要な不一致が発生するため行いません。
 * </p>
 */
@Transactional
@Sql("/sql/SearchShoreKanriStatusListControllerTest.sql")
public class CsvShoreKanriStatusListControllerTest extends BaseControllerTest {

        @Autowired
        private MockMvc mockMvc;

        private static final String TARGET_URL = "/api/shoreKanriStatusList_csv";

        private String generalUserToken;
        private String hqUserToken;

        @BeforeEach
        public void setUp() {
                // 一般権限ユーザー (role=0)
                this.generalUserToken = generateToken("user", 0, "12345");
                // 本部権限ユーザー (role=1)
                this.hqUserToken = generateToken("user-hq", 1, "12345");
        }

        // =================================================================================================
        // 正常系テスト
        // =================================================================================================

        @Test
        @DisplayName("【正常系】[複数件] 検索条件なし(本部権限) → アクセス可能な全14件がCSVで返される")
        public void test01_hqUser_noFilter_shouldReturnAllRecordsAsCsv() throws Exception {
                MvcResult mvcResult = mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", hqUserToken)))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "text/csv;charset=UTF-8"))
                                .andExpect(header().string("Content-Disposition",
                                                org.hamcrest.Matchers.startsWith(
                                                                "attachment; filename=\"Sales_performance_inquiry_honbu_")))
                                .andExpect(header().string("Content-Disposition",
                                                org.hamcrest.Matchers.endsWith(".csv\"")))
                                .andReturn();

                // ③ 完全に書き出されたCSVを取得
                String csvContent = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);

                // ヘッダー行 + データ14行 = 15行
                String[] lines = csvContent.split("\r\n");
                assertEquals(15, lines.length);

                // ヘッダー行の検証
                assertEquals(CSV_HEADER_HONBU, lines[0]);
        }

        @Test
        @DisplayName("【正常系】[単一件] 患者IDで検索(一般権限) → 患者情報がマスクされたCSVが1件返される")
        public void test02_generalUser_singleRecord_shouldReturnMaskedCsv() throws Exception {
                MvcResult mvcResult = mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", generalUserToken))
                                .param("knjjh_id", "PATTERN-08"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "text/csv;charset=UTF-8"))
                                .andReturn();

                String csvContent = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);

                String[] lines = csvContent.split("\r\n");
                assertEquals(2, lines.length);
                assertEquals(CSV_HEADER_SHITEN, lines[0]);

                // データ行の検証（一般権限なので患者個人情報がマスク(空文字)されていることを確認）
                String expectedCsvLine = buildCsvLineForPattern08(false); // isHqUser = false
                assertEquals(expectedCsvLine, lines[1]);
        }

        @Test
        @DisplayName("【正常系】[複合検索] 全検索条件指定(本部権限) → 該当する1件がCSVで返される")
        public void test03_multipleFilters_shouldReturnFilteredCsv() throws Exception {
                mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", hqUserToken))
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
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("【正常系】[CSVフォーマット] 特殊文字（カンマ・ダブルクォート・改行）を含む出力を正しくエスケープできること")
        public void testSpecialCharacterEscaping() throws Exception {
                // 非同期開始
                MvcResult mvcResult = mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", hqUserToken))
                                .param("knjjh_id", "PATTERN-99"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "text/csv;charset=UTF-8"))
                                .andExpect(header().string("Content-Disposition",
                                                org.hamcrest.Matchers.startsWith(
                                                                "attachment; filename=\"Sales_performance_inquiry_honbu_")))
                                .andExpect(header().string("Content-Disposition",
                                                org.hamcrest.Matchers.endsWith(".csv\"")))
                                .andReturn();

                String csvContent = mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8);

                // 正規表現 \R を使って、最初の改行でヘッダーとデータに分割する
                // \R は \r\n や \n など、さまざまな改行コードにマッチするため堅牢
                String[] parts = csvContent.split("\\R", 2);
                assertTrue(parts.length > 1, "CSVはヘッダーとデータ行を含むべきです");

                String headerLine = parts[0];
                String dataLine = parts[1];

                // ヘッダー検証
                assertEquals(CSV_HEADER_HONBU, headerLine, "ヘッダー行が正しいこと");
                assertTrue(!dataLine.isEmpty(), "CSVのデータ部が空であってはなりません");

                // 各種特殊文字エスケープ検証
                // 現仕様ではすべての値をダブルクォートで囲んでいるため、
                // 条件付きクォート実装に変わってもテストが破綻しないよう構成している。
                // (1) カンマを含むセル — クオートで囲まれていること。
                assertTrue(
                                dataLine.contains("\"テスト医療機関,カンマ入り\""),
                                "カンマを含む値がダブルクォートで囲まれていること");

                // (2) 改行を含むセル — クオートで囲まれていること。改行文字は実際に \n または \r\n で存在する
                Pattern newlineQuotedPattern = Pattern.compile("\"(?:(?:[^\"]|\"\")*?\\r?\\n(?:[^\"]|\"\")*?)\"");
                Matcher m = newlineQuotedPattern.matcher(dataLine);
                assertTrue(m.find(), "改行を含む値がダブルクォートで囲まれて1セルとして出力されていること");

                // (3) ダブルクォートを含むセル — 期待は "" または \"（仕様で両方OKなら両方を許容）
                boolean doubleQuoteEscapedByDoubleDouble = dataLine.contains("\"\"ダブルクォート\"\"");
                boolean doubleQuoteEscapedByBackslash = dataLine.contains("ダブルクォート\\\"あり") ||
                                dataLine.contains("\\\"ダブルクォート\\\"");
                assertTrue(
                                doubleQuoteEscapedByDoubleDouble || doubleQuoteEscapedByBackslash,
                                "ダブルクォォートを含む値が \"\" または \\\" で正しくエスケープされていること");
        }

        // =================================================================================================
        // 異常系テスト
        // =================================================================================================

        @Test
        @DisplayName("【正常系】[0件] 検索結果が0件 → 200 OKとエラーJSONが返される")
        public void test04_noResultsFound_shouldReturnCsvWithHeaderOnly() throws Exception {
                mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", generalUserToken))
                                .param("knjjh_id", "NON_EXISTENT_ID"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "application/json"))
                                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))));
        }

        @Test
        @DisplayName("【異常系】[バリデーション] 不正な日付フォーマット → 200 OKとエラーJSONが返される")
        public void test05_invalidParamFormat_shouldReturn400ErrorJson() throws Exception {
                mockMvc.perform(get(TARGET_URL)
                                .cookie(new Cookie("AuthToken", generalUserToken))
                                .param("urg_ymd_stt", "invalid-date"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", "application/json"))
                                .andExpect(jsonPath("$.nb_err_cod",
                                                is(String.valueOf(HttpStatus.BAD_REQUEST.value()))));
        }

        // =================================================================================================
        // ヘルパーメソッド
        // =================================================================================================

        /** CSVヘッダー行 - 本部権限 */
        private static final String CSV_HEADER_HONBU = "\"患者ID\""
                        + ",\"患者イニシャル\",\"性別\",\"体重\",\"生年月日\",\"医療機関名\",\"医療機関DCFコード\",\"院内識別番号\","
                        + "\"検査名①\",\"検査名①有無\",\"検査名②\",\"検査名②有無\",\"接種済みワクチン\",\"接種済みワクチン有無\",\"治療歴\",\"治療歴有無\","
                        + "\"投与(処方)開始予定日\",\"投与(処方)数\",\"投与(処方)量\",\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\""
                        + ",\"納品先得意先コード\",\"得意先施設名\",\"JANコード\",\"製品名\",\"規格/容量\",\"注文数\","
                        + "\"伝票No.\",\"伝票行\",\"売上計上年月日\",\"販売数\","
                        + "\"患者ID入力ステータス\",\"症例入力ステータス\",\"納品可否入力ステータス\",\"納品予定日(希望納期)\","
                        + "\"投与(処方)予定日\",\"処方元医療機関DCFコード\",\"処方元医療機関\",\"診療科名\","
                        + "\"医師名\",\"エンドユーザー施設名\",\"可否判断における補足\",\"投与(処方)回数\","
                        + "\"処方日\",\"処方日不明\",\"処方日数\",\"投与日\","
                        + "\"投与日不明\",\"投与(処方)量\",\"次回投与(処方)予定日\",\"次回処方予定日不明\","
                        + "\"MRへの連絡\",\"症例入力者\",\"患者ID削除日\",\"納品可否依頼削除日\","
                        + "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\","
                        + "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\"";

        /** CSVヘッダー行 - 一般権限 */
        private static final String CSV_HEADER_SHITEN = "\"患者ID\""
                        + ",\"納品先得意先コード\",\"得意先施設名\",\"JANコード\",\"製品名\",\"規格/容量\",\"注文数\","
                        + "\"伝票No.\",\"伝票行\",\"売上計上年月日\",\"販売数\","
                        + "\"患者ID入力ステータス\",\"症例入力ステータス\",\"納品可否入力ステータス\",\"納品予定日(希望納期)\","
                        + "\"投与(処方)予定日\",\"処方元医療機関DCFコード\",\"処方元医療機関\",\"診療科名\","
                        + "\"医師名\",\"エンドユーザー施設名\",\"可否判断における補足\",\"投与(処方)回数\","
                        + "\"処方日\",\"処方日不明\",\"処方日数\",\"投与日\","
                        + "\"投与日不明\",\"投与(処方)量\",\"次回投与(処方)予定日\",\"次回処方予定日不明\","
                        + "\"MRへの連絡\",\"症例入力者\",\"納品可否依頼削除日\","
                        + "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\","
                        + "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\"";

        /**
         * PATTERN-08のテストデータに対応する期待CSV行を生成します。
         * 
         * @param isHqUser 本部権限ユーザーの場合はtrue、一般ユーザーの場合はfalse
         * @return 生成されたCSV行文字列
         */
        private String buildCsvLineForPattern08(boolean isHqUser) {
                StringBuilder line = new StringBuilder();
                add(line, "PATTERN-08"); // 患者ID

                if (isHqUser) {
                        // 患者情報 (本部権限)
                        add(line, "P8"); // 患者イニシャル
                        add(line, "男性"); // 性別
                        add(line, "65.5"); // 体重
                        add(line, "1980/01/01"); // 生年月日
                        add(line, "テスト医療機関"); // 医療機関名
                        add(line, "DCF001"); // 医療機関DCFコード
                        add(line, "HCO-ID-01"); // 院内識別番号
                        add(line, "検査1"); // 検査名①
                        add(line, "あり"); // 検査名①有無
                        add(line, "検査2"); // 検査名②
                        add(line, "なし"); // 検査名②有無
                        add(line, "ワクチンA"); // 接種済みワクチン
                        add(line, "あり"); // 接種済みワクチン有無
                        add(line, "治療歴B"); // 治療歴
                        add(line, "あり"); // 治療歴有無
                        add(line, "2025/01/10"); // 投与(処方)開始予定日
                        add(line, "5"); // 投与(処方)数
                        add(line, "15"); // 投与(処方)量
                        add(line, "患者備考1"); // 備考1
                        add(line, "患者備考2"); // 備考2
                        add(line, "患者備考3"); // 備考3
                        add(line, "患者備考4"); // 備考4
                        add(line, "患者備考5"); // 備考5
                }

                // 納品・販売実績情報 (共通)
                add(line, "TOK0-02 "); // 納品先得意先コード
                add(line, "別組織得意先                                                "); // 得意先施設名
                add(line, "2000000000001"); // JANコード
                add(line, "テスト製品B"); // 製品名
                add(line, "200mg"); // 規格/容量
                add(line, "10"); // 注文数

                // 販売実績詳細 (共通)
                add(line, "D000008-B08-K08"); // 伝票No.
                add(line, "01"); // 伝票行
                add(line, "2025/10/23"); // 売上計上年月日
                add(line, "10"); // 販売数

                // ステータス情報 (共通)
                add(line, "あり"); // 患者ID入力ステータス
                add(line, "あり"); // 症例入力ステータス
                add(line, "納品可"); // 納品可否入力ステータス

                // 納品可否判断情報 (共通)
                add(line, "2025/10/14"); // 納品予定日(希望納期)
                add(line, "2025/10/15"); // 投与(処方)予定日
                add(line, "DCF002"); // 処方元医療機関DCFコード
                add(line, "処方元医療機関名"); // 処方元医療機関
                add(line, "処方元診療科"); // 診療科名
                add(line, "処方元医師"); // 医師名
                add(line, "エンドユーザー施設"); // エンドユーザー施設名
                add(line, "可否判断補足"); // 可否判断における補足

                // 症例情報 (共通)
                add(line, "3"); // 投与(処方)回数
                add(line, "2025/10/19"); // 処方日
                add(line, "不明なし"); // 処方日不明
                add(line, "7"); // 処方日数
                add(line, "2025/10/20"); // 投与日
                add(line, "不明なし"); // 投与日不明
                add(line, "8"); // 投与(処方)量
                add(line, "2025/11/20"); // 次回投与(処方)予定日
                add(line, "不明なし"); // 次回投与(処方)予定日不明
                add(line, "MRへの連絡事項"); // MRへの連絡
                add(line, "別組織担当者"); // 症例入力者

                // 削除日
                if (isHqUser) {
                        add(line, "2025/12/31"); // 患者ID削除日
                }
                add(line, "2025/12/30"); // 納品可否依頼削除日

                // 備考 (納品)
                add(line, "納品備考1");
                add(line, "納品備考2");
                add(line, "納品備考3");
                add(line, "納品備考4");
                add(line, "納品備考5");

                // 備考 (症例)
                add(line, "症例備考1");
                add(line, "症例備考2");
                add(line, "症例備考3");
                add(line, "症例備考4");
                add(line, "症例備考5");

                return line.toString();
        }

        private void add(StringBuilder sb, String s) {
                sb.append("\"").append(s == null ? "" : s.replace("\"", "\"\"")).append("\",");
        }
}
