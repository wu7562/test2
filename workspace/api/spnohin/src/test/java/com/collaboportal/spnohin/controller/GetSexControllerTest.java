package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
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
@Sql("/sql/GetSexControllerTest.sql")
class GetSexControllerTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 正常系: 性別マスタが全件取得できるケース
     * DBに複数の性別データが存在する場合に、APIを呼び出すテスト。
     * HTTPステータス200 OKと共に、DBに存在する性別マスタの全件が
     * キー数字の昇順で正しく返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("正常系: 性別マスタが全件取得できるケース")
    void testGetSex_success() throws Exception {
        mockMvc.perform(get("/api/sex_search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lst_sex_inf", hasSize(4)))
                .andExpect(jsonPath("$.lst_sex_inf[0].sex_cod").value("0"))
                .andExpect(jsonPath("$.lst_sex_inf[0].kanja_sex").value("不明"))
                .andExpect(jsonPath("$.lst_sex_inf[1].sex_cod").value("1"))
                .andExpect(jsonPath("$.lst_sex_inf[1].kanja_sex").value("男性"))
                .andExpect(jsonPath("$.lst_sex_inf[2].sex_cod").value("2"))
                .andExpect(jsonPath("$.lst_sex_inf[2].kanja_sex").value("女性"))
                .andExpect(jsonPath("$.lst_sex_inf[3].sex_cod").value("9"))
                .andExpect(jsonPath("$.lst_sex_inf[3].kanja_sex").value("適応不能"));
    }

    /**
     * 異常系: 性別マスタが0件でエラーとなるケース
     * DBに性別データが1件も存在しない場合に、APIを呼び出すテスト。
     * HTTPステータス404 Not Foundに対応するエラーコードが返却されることを検証する。
     * 
     * @throws Exception MockMvcの実行時に発生する例外
     */
    @Test
    @DisplayName("異常系: 性別マスタが0件でエラーとなるケース")
    @Sql("/sql/GetSexControllerTest_empty.sql") // このテストのみ空のDBで実行
    void testGetSex_notFound() throws Exception {
        mockMvc.perform(get("/api/sex_search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.NOT_FOUND.value()))))
                .andExpect(jsonPath("$.lst_sex_inf").doesNotExist());
    }
}
