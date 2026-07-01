package com.scotiabank.middleware.petcommand.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Create pet transaction response")
public record CreatePetResponse(
        @Schema(description = "Unique transaction identifier")
        UUID transactionId,

        @Schema(description = "Transaction creation date")
        OffsetDateTime dateCreated,

        @Schema(description = "Pet status", example = "available")
        String status,

        @Schema(description = "Pet name", example = "testingPet1")
        String name
) {
}