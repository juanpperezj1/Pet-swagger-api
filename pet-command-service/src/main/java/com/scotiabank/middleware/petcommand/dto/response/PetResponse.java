package com.scotiabank.middleware.petcommand.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Pet response information")
public record PetResponse(
        @Schema(description = "Pet identifier", example = "1")
        Long id,

        @Schema(description = "Pet name", example = "dog")
        String name,

        @Schema(description = "Pet status", example = "available")
        String status
) {
}