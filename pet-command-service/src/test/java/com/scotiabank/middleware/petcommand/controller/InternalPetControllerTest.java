package com.scotiabank.middleware.petcommand.controller;

import com.scotiabank.middleware.petcommand.application.PetCommandService;
import com.scotiabank.middleware.petcommand.dto.response.PetResponse;
import com.scotiabank.middleware.petcommand.exception.PetNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.scotiabank.middleware.petcommand.infrastructure.client.AuditClient;

@WebMvcTest(InternalPetController.class)
class InternalPetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetCommandService petCommandService;

    @MockitoBean
    private AuditClient auditClient;

    @Test
    void shouldReturnPetById() throws Exception {
        when(petCommandService.getPetById(1L))
                .thenReturn(new PetResponse(1L, "dog", "available"));

        mockMvc.perform(get("/internal/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("dog"))
                .andExpect(jsonPath("$.status").value("available"));
    }

    @Test
    void shouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        Mockito.when(petCommandService.getPetById(999L))
                .thenThrow(new PetNotFoundException(999L));

        mockMvc.perform(get("/internal/pets/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PET_NOT_FOUND"));
    }
}