package com.scotiabank.middleware.petcommand.exception;

import com.scotiabank.middleware.petcommand.dto.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        List<String> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        return buildError(
                ErrorCode.VALIDATION_ERROR.name(),
                "Invalid request body",
                request.getRequestURI(),
                HttpStatus.BAD_REQUEST,
                details
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handlePathValidation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        return buildError(
                ErrorCode.VALIDATION_ERROR.name(),
                "Invalid request parameter",
                request.getRequestURI(),
                HttpStatus.BAD_REQUEST,
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(PetNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePetNotFound(
            PetNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildError(
                exception.getErrorCode().name(),
                exception.getMessage(),
                request.getRequestURI(),
                HttpStatus.NOT_FOUND,
                List.of()
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException exception,
            HttpServletRequest request
    ) {
        return buildError(
                exception.getErrorCode().name(),
                exception.getMessage(),
                request.getRequestURI(),
                HttpStatus.BAD_REQUEST,
                List.of()
        );
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ErrorResponse> handleRestClientException(
            RestClientException exception,
            HttpServletRequest request
    ) {
        return buildError(
                ErrorCode.EXTERNAL_API_ERROR.name(),
                "External service communication error",
                request.getRequestURI(),
                HttpStatus.BAD_GATEWAY,
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception exception,
            HttpServletRequest request
    ) {
        return buildError(
                ErrorCode.INTERNAL_SERVER_ERROR.name(),
                "Unexpected internal server error",
                request.getRequestURI(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                List.of(exception.getMessage())
        );
    }

    private ResponseEntity<ErrorResponse> buildError(
            String code,
            String message,
            String path,
            HttpStatus status,
            List<String> details
    ) {
        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(
                        code,
                        message,
                        path,
                        status.value(),
                        Instant.now(),
                        details
                ));
    }
}