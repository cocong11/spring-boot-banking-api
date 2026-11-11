package com.bank.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "jwt.secret=test-secret-key-012345678901234567890123456789")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginWithWrongPasswordShouldReturn401() throws Exception {

        String registerBody = """
                {
                    "username": "auth_alice",
                    "password": "Password123"
                }
                """;

        mockMvc.perform(
                post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody)
        )
        .andExpect(status().isOk());

        String loginBody = """
                {
                    "username": "auth_alice",
                    "password": "WRONG_PASSWORD"
                }
                """;

        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody)
        )
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.error").value("Invalid username or password"));
    }

    @Test
    void loginWithBlankPasswordShouldReturn400() throws Exception {

        String loginBody = """
            {
                "username": "alice",
                "password": ""
            }
            """;

        mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("password: Password must not be blank"));
    }

    @Test
    void authenticatedUserShouldAccessOwnProfile() throws Exception {
        String registerBody = """
            {
                "username": "profile_alice",
                "password": "Password123"
            }
            """;

        mockMvc.perform(
            post("/api/users/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerBody)
        )
        .andExpect(status().isOk());

        String loginBody = """
            {
                "username": "profile_alice",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andReturn();

        String token = JsonPath.read(
            loginResult.getResponse().getContentAsString(),
            "$.token"
        );

        mockMvc.perform(
            get("/api/users/me")
                    .header("Authorization", "Bearer " + token)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("profile_alice"))
        .andExpect(jsonPath("$.balance").value(0))
        .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void unauthenticatedUserShouldNotAccessProfile() throws Exception {

        mockMvc.perform(
            get("/api/users/me")
        )
        .andExpect(status().isForbidden());
    }
}
