package com.scotiabank.middleware.petcommand.dto.external;

public record PetStorePetResponse(
        Long id,
        String name,
        String status
) {
}