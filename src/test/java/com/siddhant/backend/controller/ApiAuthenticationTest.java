package com.siddhant.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.siddhant.backend.dto.AuthResponse;
import com.siddhant.backend.dto.EventRequest;
import com.siddhant.backend.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiAuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registrationIssuesJwtAndProtectsEventRoutes() throws Exception {
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "api-attendee",
                                  "password": "secure-pass-123",
                                  "email": "api-attendee@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(
                registerResult.getResponse().getContentAsString(),
                AuthResponse.class);

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/events").header("Authorization", "Bearer " + auth.getToken()))
                .andExpect(status().isOk());

        EventRequest request = new EventRequest(
                "ADMIN-ONLY",
                "Private event",
                "Main hall",
                Event.EventCategory.CONCERT,
                LocalDateTime.now().plusDays(2),
                new BigDecimal("20.00"),
                10);
        mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + auth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "api-attendee",
                                  "password": "secure-pass-123"
                                }
                                """))
                .andExpect(status().isOk());
    }
}
