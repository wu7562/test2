package com.collaboportal.common.controller;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SystemSettingsController.class)
@TestPropertySource(properties = {
                "URL_PASS_CHANGE=https://portal.example/pass-change",
                "URL_LOGOUT=https://auth.example/logout",
                "collaboportal_client_id_web=test-client",
                "collaboportal_baseurl=https://stg.example"
})
class SystemSettingsControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void shouldBuildLogoutUrlUsingIncomingRequestHost() throws Exception {
                mockMvc.perform(
                                get("/system_setting")
                                                .secure(true)
                                                .header(HttpHeaders.HOST, "tenant.example"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.pass_change_url", equalTo("https://portal.example/pass-change")))
                                .andExpect(jsonPath("$.logout_url",
                                                equalTo("https://auth.example/logout?returnTo=https://tenant.example&client_id=test-client")));
        }

}
