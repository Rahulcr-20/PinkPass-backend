package com.hostelease.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class OutpassControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("REST API: Create outpass, verify wrong OTP is rejected (400), correct OTP is approved (200)")
    void testOutpassCreationAndOtpVerificationApi() throws Exception {
        // 1. Create Outpass
        Map<String, Object> req = new HashMap<>();
        req.put("name", "Pooja");
        req.put("regNo", "2026MT7042");
        req.put("type", "General Outpass");
        req.put("reason", "Family Function");
        req.put("departureDate", LocalDateTime.now().plusDays(1).toString());
        req.put("returnDate", LocalDateTime.now().plusDays(2).toString());

        MvcResult result = mockMvc.perform(post("/api/outpasses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PARENT_PENDING")))
                .andExpect(jsonPath("$.otp").isNotEmpty())
                .andReturn();

        JsonNode responseNode = objectMapper.readTree(result.getResponse().getContentAsString());
        String outpassId = responseNode.get("id").asText();
        String correctOtp = responseNode.get("otp").asText();
        assertNotNull(outpassId);
        assertNotNull(correctOtp);

        // 2. Verify with Incorrect OTP -> Expect 400 Bad Request
        Map<String, String> wrongOtpReq = Map.of("otp", "0000");
        mockMvc.perform(post("/api/outpasses/" + outpassId + "/verify-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(wrongOtpReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());

        // 3. Verify with Correct OTP -> Expect 200 OK & Status ADVISOR_PENDING
        Map<String, String> rightOtpReq = Map.of("otp", correctOtp);
        mockMvc.perform(post("/api/outpasses/" + outpassId + "/verify-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rightOtpReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ADVISOR_PENDING")));
    }

    @Test
    @DisplayName("REST API: Parent approval via decision endpoint without OTP is rejected with 400")
    void testParentDecisionWithoutOtpRejected() throws Exception {
        // Create Outpass
        Map<String, Object> req = new HashMap<>();
        req.put("name", "Pooja");
        req.put("regNo", "2026MT7042");
        req.put("type", "Medical Leave");
        req.put("reason", "Hospital checkup");
        req.put("departureDate", LocalDateTime.now().plusDays(1).toString());
        req.put("returnDate", LocalDateTime.now().plusDays(1).plusHours(5).toString());

        MvcResult result = mockMvc.perform(post("/api/outpasses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        String outpassId = node.get("id").asText();

        // Attempt decision approve without OTP
        Map<String, String> decisionReq = Map.of("role", "parent", "decision", "approve");
        mockMvc.perform(post("/api/outpasses/" + outpassId + "/decision")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(decisionReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid parent verification OTP. Approval requires entering the correct OTP sent to the parent."));
    }
}
