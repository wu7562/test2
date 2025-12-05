package com.collaboportal.spnohin.config.resolver;

import com.collaboportal.spnohin.test.BaseControllerTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.Cookie;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserIdArgumentResolverTest extends BaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetUserId() throws Exception {
        final String testUserId = "test-user-123";

        String token = generateToken(testUserId);

        // 2. Perform request with token
        mockMvc.perform(get("/api/test/userId")
                        .cookie(new Cookie("AuthToken", token)))
                .andExpect(status().isOk())
                .andExpect(content().string(testUserId));
    }
}
