package com.scotiabank.middleware.petcommand.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request body to create a pet transaction")
public record PetRequest(

        @Schema(description = "Pet identifier", example = "10000023")
        @NotNull(message = "id is required")
        @Positive(message = "id must be greater than zero")
        Long id,

        @Schema(description = "Pet status", example = "available")
        @NotBlank(message = "status is required")
        String status,

        @Schema(description = "Pet name", example = "testingPet1")
        @NotBlank(message = "name is required")
        String name
) {
}