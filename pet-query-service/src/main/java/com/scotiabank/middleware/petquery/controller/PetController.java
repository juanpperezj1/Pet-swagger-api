package com.scotiabank.middleware.petquery.controller;

import com.scotiabank.middleware.petquery.application.PetQueryService;
import com.scotiabank.middleware.petquery.dto.response.PetResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
@Validated
@Tag(name = "Pet Query API", description = "Public API for pet query operations")
public class PetController {

    private final PetQueryService petQueryService;

    @GetMapping("/{petId}")
    @Operation(
            summary = "Get pet by id",
            description = "Retrieves pet information through the middleware query flow: pet-query-service → pet-command-service → Petstore API."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet found successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pet id"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public PetResponse getPetById(@PathVariable @Positive Long petId) {
        return petQueryService.getPetById(petId);
    }
}