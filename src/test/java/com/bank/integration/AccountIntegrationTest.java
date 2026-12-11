package com.bank.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "jwt.secret=test-secret-key-012345678901234567890123456789")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class AccountIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void negativeDepositShouldReturn400() throws Exception {

        String registerBody = """
                {
                    "username": "account_alice",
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
                    "username": "account_alice",
                    "password": "Password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody)
        )
        .andExpect(status().isOk())
        .andReturn();

        String token = JsonPath.read(
                loginResult.getResponse().getContentAsString(),
                "$.token"
        );

        String depositBody = """
                {
                    "amount": -10
                }
                """;

        mockMvc.perform(
                post("/api/accounts/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void insufficientBalanceWithdrawalShouldReturn409() throws Exception {

        String registerBody = """
            {
                "username": "withdraw_alice",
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
                "username": "withdraw_alice",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isOk())
        .andReturn();

        String token = JsonPath.read(
            loginResult.getResponse().getContentAsString(),
            "$.token"
        );

        String depositBody = """
            {
                "amount": 100
            }
            """;

        mockMvc.perform(
            post("/api/accounts/deposit")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(depositBody)
        )
        .andExpect(status().isOk());

        String withdrawBody = """
            {
                "amount": 1000
            }
            """;

        mockMvc.perform(
            post("/api/accounts/withdraw")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(withdrawBody)
        )
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void blankTransferRecipientShouldReturn400() throws Exception {

        String registerBody = """
            {
                "username": "transfer_alice",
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
                "username": "transfer_alice",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isOk())
        .andReturn();

        String token = JsonPath.read(
            loginResult.getResponse().getContentAsString(),
            "$.token"
        );

        String transferBody = """
            {
                "toUsername": "",
                "amount": 10
            }
            """;

        mockMvc.perform(
            post("/api/accounts/transfer")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(transferBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value(
            "toUsername: Recipient username must not be blank"
        ));
    }

    @Test
    void invalidTransferAmountShouldReturn400() throws Exception {

        String registerBody = """
            {
                "username": "transfer_amount_alice",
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
                "username": "transfer_amount_alice",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isOk())
        .andReturn();

        String token = JsonPath.read(
            loginResult.getResponse().getContentAsString(),
            "$.token"
        );

        String transferBody = """
            {
                "toUsername": "bob",
                "amount": 0
            }
            """;

        mockMvc.perform(
            post("/api/accounts/transfer")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(transferBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value(
            "amount: Amount must be greater than 0"
        ));
    }

    @Test
    void depositWithTooManyDecimalPlacesShouldReturn400() throws Exception {

        String registerBody = """
            {
                "username": "decimal_alice",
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
                "username": "decimal_alice",
                "password": "Password123"
            }
            """;

        MvcResult loginResult = mockMvc.perform(
            post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody)
        )
        .andExpect(status().isOk())
        .andReturn();

        String token = JsonPath.read(
            loginResult.getResponse().getContentAsString(),
            "$.token"
        );

        String depositBody = """
            {
                "amount": 10.123
            }
            """;

        mockMvc.perform(
            post("/api/accounts/deposit")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(depositBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value(
            "amount: Amount must have at most 2 decimal places"
        ));
    }
}
