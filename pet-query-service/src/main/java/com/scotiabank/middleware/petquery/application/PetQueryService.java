package com.scotiabank.middleware.petquery.application;

import com.scotiabank.middleware.petquery.dto.response.PetResponse;
import com.scotiabank.middleware.petquery.infrastructure.client.PetCommandClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetQueryService {

    private final PetCommandClient petCommandClient;

    public PetResponse getPetById(Long petId) {
        log.info("Processing public query request. petId={}", petId);
        return petCommandClient.getPetById(petId);
    }
}