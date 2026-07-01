package com.scotiabank.middleware.petcommand.controller;

import com.scotiabank.middleware.petcommand.application.PetCommandService;
import com.scotiabank.middleware.petcommand.dto.response.PetResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/internal/pets")
@RequiredArgsConstructor
@Tag(name = "Internal Pet API", description = "Internal endpoints for pet command operations")
public class InternalPetController {

    private final PetCommandService petCommandService;

    @GetMapping("/{petId}")
    @Operation(
            summary = "Get pet by id from external Petstore",
            description = "Internal endpoint used by pet-query-service to retrieve pet data from the external Petstore API."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet found successfully"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "502", description = "External Petstore communication error")
    })
    public PetResponse getPetById(@PathVariable Long petId) {
        return petCommandService.getPetById(petId);
    }
}