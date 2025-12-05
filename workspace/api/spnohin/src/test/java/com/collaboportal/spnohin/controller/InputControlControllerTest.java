
package com.collaboportal.spnohin.controller;

import com.collaboportal.common.utils.Message;
import com.collaboportal.spnohin.test.BaseControllerTest;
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
@Sql("/sql/InputControlControllerTest.sql")
class InputControlControllerTest extends BaseControllerTest {

        @Autowired
        private MockMvc mockMvc;

        /**
         * 正常系ケース1: 画面IDと企画IDに基づく入力制御情報の取得
         * 
         * 指定した画面ID「DSN001」と企画ID「12345」に対して、複数件の入力制御情報が存在する場合に
         * 正常に情報が取得できることを確認する。
         * 
         * レスポンスはHTTPステータス200で返却され、入力制御リストの件数や各項目の値が期待通りであることを検証する。
         * 
         */

        @Test
        void testGetInputControl_success() throws Exception {
                mockMvc.perform(get("/api/input_control")
                                .param("gamenId", "DSN001")
                                .param("kikakuId", "12345"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                                .andExpect(jsonPath("$.inputControlList.length()").value(2))
                                .andExpect(jsonPath("$.inputControlList[0].komokuId").value("item1"))
                                .andExpect(jsonPath("$.inputControlList[0].inputEnabled").value(true))
                                .andExpect(jsonPath("$.inputControlList[1].komokuId").value("item2"))
                                .andExpect(jsonPath("$.inputControlList[1].inputEnabled").value(false));

                // 他の画面ID・企画IDの組み合わせに対しても、正常に情報が取得できるパターンを検証
                mockMvc.perform(get("/api/input_control")
                                .param("gamenId", "DSN101")
                                .param("kikakuId", "54321"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                                .andExpect(jsonPath("$.inputControlList.length()").value(1))
                                .andExpect(jsonPath("$.inputControlList[0].komokuId").value("itemA"))
                                .andExpect(jsonPath("$.inputControlList[0].inputEnabled").value(true));

                mockMvc.perform(get("/api/input_control")
                                .param("gamenId", "DSN201")
                                .param("kikakuId", "54321"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nb_err_cod", is(String.valueOf(HttpStatus.OK.value()))))
                                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_SUCCESS)))
                                .andExpect(jsonPath("$.inputControlList.length()").value(1))
                                .andExpect(jsonPath("$.inputControlList[0].komokuId").value("itemB"))
                                .andExpect(jsonPath("$.inputControlList[0].inputEnabled").value(true));
        }

        /**
         * 異常系ケース1: 画面IDのバリデーションエラー
         * 
         * 画面IDパラメータに空文字を指定した場合、バリデーションによりエラーが発生することを確認する。
         * 
         * レスポンスはHTTPステータス400に対応するエラーコードと警告レベルのエラー情報が返却されることを検証する。
         * 
         */

        @Test
        void testGetInputControls_validationError() throws Exception {
                mockMvc.perform(get("/api/input_control")
                                .param("gamenId", "")
                                .param("kikakuId", "12345"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nb_err_cod", is("400")))
                                .andExpect(jsonPath("$.err_level", is(Message.ERROR_LEVEL_WARNING)));
        }
}
