package com.scotiabank.middleware.petquery.controller;

import com.scotiabank.middleware.petquery.application.PetQueryService;
import com.scotiabank.middleware.petquery.dto.response.PetResponse;
import com.scotiabank.middleware.petquery.exception.PetNotFoundException;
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

@WebMvcTest(PetController.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetQueryService petQueryService;

    @Test
    void shouldReturnPetById() throws Exception {
        when(petQueryService.getPetById(1L))
                .thenReturn(new PetResponse(1L, "doggie", "available"));

        mockMvc.perform(get("/api/pet/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("doggie"))
                .andExpect(jsonPath("$.status").value("available"));
    }

    @Test
    void shouldReturnBadRequestWhenPetIdIsInvalid() throws Exception {
        mockMvc.perform(get("/api/pet/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        Mockito.when(petQueryService.getPetById(999L))
                .thenThrow(new PetNotFoundException(999L));

        mockMvc.perform(get("/api/pet/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PET_NOT_FOUND"));
    }
}