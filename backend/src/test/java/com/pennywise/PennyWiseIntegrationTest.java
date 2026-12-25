package com.pennywise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PennyWiseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCoreFlowAndPrivacyIsolation() throws Exception {
        // 1. Register User A
        MvcResult regA = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"email":"alice@example.com","password":"correcthorsebatterystaple","fullName":"Alice Miller"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
        String tokenA = objectMapper.readTree(regA.getResponse().getContentAsString()).get("accessToken").asText();

        // 2. Register User B
        MvcResult regB = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"email":"bob@example.com","password":"correcthorsebatterystaple","fullName":"Bob Smith"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
        String tokenB = objectMapper.readTree(regB.getResponse().getContentAsString()).get("accessToken").asText();

        // 3. User A creates a PRIVATE transaction
        MvcResult txRes = mockMvc.perform(post("/api/v1/transactions")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"type":"EXPENSE","amount":"42.50","currency":"USD","title":"Coffee & Groceries","visibility":"PRIVATE"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("42.50"))
                .andExpect(jsonPath("$.visibility").value("PRIVATE"))
                .andReturn();
        String txId = objectMapper.readTree(txRes.getResponse().getContentAsString()).get("id").asText();

        // 4. User B lists transactions -> must NOT see User A's private transaction
        MvcResult listB = mockMvc.perform(get("/api/v1/transactions")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode itemsB = objectMapper.readTree(listB.getResponse().getContentAsString()).get("items");
        assertThat(itemsB).isEmpty();

        // 5. User A creates a budget & goal
        mockMvc.perform(post("/api/v1/budgets")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Monthly Groceries","limit":"200.00","currency":"USD"}
                        """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/goals")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Emergency Fund","target":"1000.00","currency":"USD"}
                        """))
                .andExpect(status().isCreated());

        // 6. AI Assistant requires explicit consent first (403)
        mockMvc.perform(post("/api/v1/ai/messages")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"prompt":"How much did I spend?"}
                        """))
                .andExpect(status().isForbidden());

        // 7. Enable AI consent -> AI answers with sourcePeriod
        mockMvc.perform(patch("/api/v1/me")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"aiConsentEnabled":true}
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ai/messages")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"prompt":"How much did I spend?"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcePeriod").isNotEmpty())
                .andExpect(jsonPath("$.suggestionOnly").value(true));

        // 8. User A creates a family workspace, invites User B, User B accepts, User A shares transaction
        MvcResult wsRes = mockMvc.perform(post("/api/v1/workspaces")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Miller Household","defaultCurrency":"USD"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
        String wsId = objectMapper.readTree(wsRes.getResponse().getContentAsString()).get("id").asText();

        MvcResult invRes = mockMvc.perform(post("/api/v1/workspaces/" + wsId + "/invitations")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"email":"bob@example.com","role":"CONTRIBUTOR"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
        String invId = objectMapper.readTree(invRes.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/invitations/" + invId + "/accept")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(post("/api/v1/shares")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                            {"entityType":"TRANSACTION","entityId":"%s","workspaceId":"%s"}
                        """, txId, wsId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visibility").value("SHARED"));

        // Now User B can see the explicitly shared transaction
        MvcResult listBAfterShare = mockMvc.perform(get("/api/v1/transactions")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(listBAfterShare.getResponse().getContentAsString()).get("items")).hasSize(1);

        // 9. Trends & Recurring Rules
        mockMvc.perform(get("/api/v1/insights/trends")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/recurring-rules")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"title":"Internet Bill","amount":"65.00","type":"EXPENSE","frequency":"MONTHLY"}
                        """))
                .andExpect(status().isCreated());

        // 10. Security & Business Rule Verification
        // Non-admin user cannot access /api/v1/admin/overview (403)
        mockMvc.perform(get("/api/v1/admin/overview")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());

        // Outdated app version receives 426 Upgrade Required (FR-53)
        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + tokenA)
                        .header("X-App-Version", "0.0.1"))
                .andExpect(status().isUpgradeRequired());

        // Invalid registration input returns 400 ProblemDetail with correlationId
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"email":"not-an-email","password":"short","fullName":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isMap())
                .andExpect(jsonPath("$.correlationId").isNotEmpty());

        // BR-10: User A cannot create a second workspace
        mockMvc.perform(post("/api/v1/workspaces")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Second Workspace","defaultCurrency":"USD"}
                        """))
                .andExpect(status().isBadRequest());

        // BR-14: Deleting shared transaction revokes share so User B no longer sees it
        mockMvc.perform(delete("/api/v1/transactions/" + txId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());

        MvcResult listBAfterDelete = mockMvc.perform(get("/api/v1/transactions")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(listBAfterDelete.getResponse().getContentAsString()).get("items")).isEmpty();
    }
}
