package com.scotiabank.middleware.petquery.exception;

public class ExternalApiException extends BusinessException {

    public ExternalApiException(String message) {
        super(ErrorCode.EXTERNAL_API_ERROR, message);
    }
}