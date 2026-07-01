package com.scotiabank.middleware.petquery.exception;

public class PetNotFoundException extends BusinessException {

    public PetNotFoundException(Long petId) {
        super(ErrorCode.PET_NOT_FOUND, "Pet not found with id: " + petId);
    }
}