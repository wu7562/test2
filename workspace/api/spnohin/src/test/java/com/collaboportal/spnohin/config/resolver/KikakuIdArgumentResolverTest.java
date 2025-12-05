package com.collaboportal.spnohin.config.resolver;

import com.collaboportal.spnohin.test.BaseControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.Cookie;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class KikakuIdArgumentResolverTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetKikakuId() throws Exception {
        String token = generateToken("test-user", 0, "prj1");

        mockMvc.perform(get("/api/test/kikakuId")
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(content().string("prj1"));
    }

    @Test
    void testGetKikakuIds() throws Exception {
        String token = generateToken("test-user", 0, "prj1,prj2,prj3");

        mockMvc.perform(get("/api/test/kikakuIds")
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(content().string("prj1,prj2,prj3"));
    }
}
