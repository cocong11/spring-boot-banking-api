package com.bank.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "jwt.secret=test-secret-key-012345678901234567890123456789")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class UserRegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerShouldIgnoreClientBalanceAndHideSensitiveFields() throws Exception {

        String requestBody = """
                {
                    "username": "integration_alice",
                    "password": "Password123",
                    "balance": 999999.99
                }
                """;

        mockMvc.perform(
                post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("integration_alice"))
        .andExpect(jsonPath("$.balance").value(0))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.authorities").doesNotExist())
        .andExpect(jsonPath("$.enabled").doesNotExist())
        .andExpect(jsonPath("$.credentialsNonExpired").doesNotExist())
        .andExpect(jsonPath("$.accountNonExpired").doesNotExist())
        .andExpect(jsonPath("$.accountNonLocked").doesNotExist());
    }

    @Test
    void duplicateUsernameShouldReturn409() throws Exception {

        String requestBody = """
            {
                "username": "duplicate_alice",
                "password": "Password123"
            }
            """;

        mockMvc.perform(
            post("/api/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
        )
        .andExpect(status().isOk());

        mockMvc.perform(
            post("/api/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
        )
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.error").value("Username already exists"));
    }

    @Test
    void blankUsernameShouldReturn400() throws Exception {

        String requestBody = """
            {
                "username": "",
                "password": "Password123"
            }
            """;

        mockMvc.perform(
            post("/api/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value(
            "username: Username must not be blank"
        ));
    }

    @Test
    void blankPasswordShouldReturn400() throws Exception {

        String requestBody = """
            {
                "username": "blank_password_user",
                "password": ""
            }
            """;

        mockMvc.perform(
            post("/api/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value(
            "password: Password must not be blank"
        ));
    }

}
