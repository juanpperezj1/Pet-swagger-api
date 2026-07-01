package com.scotiabank.middleware.petcommand.controller;

import com.scotiabank.middleware.petcommand.application.PetCommandService;
import com.scotiabank.middleware.petcommand.dto.request.PetRequest;
import com.scotiabank.middleware.petcommand.dto.response.CreatePetResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
@Tag(name = "Pet Command API", description = "Public API for pet command operations")
public class PetController {

    private final PetCommandService petCommandService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create pet transaction",
            description = "Creates a pet transaction response with transactionId, dateCreated, status and name."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pet transaction created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public CreatePetResponse createPet(@Valid @RequestBody PetRequest request) {
        return petCommandService.createPet(request);
    }
}