package com.scotiabank.middleware.petcommand.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scotiabank.middleware.petcommand.application.PetCommandService;
import com.scotiabank.middleware.petcommand.dto.request.PetRequest;
import com.scotiabank.middleware.petcommand.dto.response.CreatePetResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.scotiabank.middleware.petcommand.infrastructure.client.AuditClient;

@WebMvcTest(PetController.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetCommandService petCommandService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuditClient auditClient;

    @Test
    void shouldCreatePetTransaction() throws Exception {
        CreatePetResponse response = new CreatePetResponse(
                UUID.fromString("8d9fa497-42b0-4eb7-a3db-13b7b0c8a3c2"),
                OffsetDateTime.parse("2026-07-01T18:10:25Z"),
                "available",
                "testingPet1"
        );

        Mockito.when(petCommandService.createPet(any(PetRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/pet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 10000023,
                                  "status": "available",
                                  "name": "testingPet1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value("8d9fa497-42b0-4eb7-a3db-13b7b0c8a3c2"))
                .andExpect(jsonPath("$.status").value("available"))
                .andExpect(jsonPath("$.name").value("testingPet1"));
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/api/pet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 0,
                                  "status": "",
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}