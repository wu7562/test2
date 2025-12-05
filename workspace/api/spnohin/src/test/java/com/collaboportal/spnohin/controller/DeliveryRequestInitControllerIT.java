package com.collaboportal.spnohin.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/insert-test-data.sql")
class DeliveryRequestInitControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("通しテスト - 正常系: 存在するIDを指定して正常なデータが返ること")
    void deliveryRequestInit_Integration_Normal() throws Exception {
        String testId = "15F1D090-EFA7-4E01-96A5-EDAEB5C09998";

        mockMvc.perform(get("/api/deliveryRequest_init")
                .param("nohinkahi_joho_id", testId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nb_err_cod").value("200"))
                .andExpect(jsonPath("$.detail.kikaku_id").value("101"))
                .andExpect(jsonPath("$.detail.kikaku_mei").value("新薬SP企画A"))
                .andExpect(jsonPath("$.detail.knjjh_id").value("KANJA0001"))
                .andExpect(jsonPath("$.detail.nouhin_kahi_cd").value("0"))
                .andExpect(jsonPath("$.detail.juhachu_ymd").value("2025/09/25"));
    }

    @Test
    @DisplayName("通しテスト - データ0件: 存在しないIDを指定して200 OKとエラーボディ(404)が返ること")
    void deliveryRequestInit_Integration_NotFound() throws Exception {
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        mockMvc.perform(get("/api/deliveryRequest_init")
                .param("nohinkahi_joho_id", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value("404"))
                .andExpect(jsonPath("$.err_msg").value("対象のデータが見つかりません。"))
                .andExpect(jsonPath("$.detail").doesNotExist());
    }

    @Test
    @DisplayName("通しテスト - バリデーションエラー: ID未指定で200 OKとエラーボディ(400)が返ること")
    void deliveryRequestInit_Integration_MissingId() throws Exception {
        mockMvc.perform(get("/api/deliveryRequest_init")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value("400"));
    }

    @Test
    @DisplayName("通しテスト - バリデーションエラー: ID空文字で200 OKとエラーボディ(400)が返ること")
    void deliveryRequestInit_Integration_EmptyId() throws Exception {
        mockMvc.perform(get("/api/deliveryRequest_init")
                .param("nohinkahi_joho_id", "")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nb_err_cod").value("400"));
    }
}