package com.iprody.crm.inquiry_service.exceptions;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Optional;

@Slf4j
@ControllerAdvice
public class ExceptionControllerAdvice {

    private static final Map<Class<? extends RuntimeException>, ErrorCodes> ERROR_CODES_MAP = Map.of(
            InquiryNotFoundException.class, ErrorCodes.NOT_FOUND,
            InquiryUnknownServerError.class, ErrorCodes.UNKNOWN_SERVER_ERROR,
            InquiryValidationException.class, ErrorCodes.VALIDATION_ERROR,
            ThirdPartyServiceUnavailableException.class, ErrorCodes.THIRD_PARTY_SERVICE_UNAVAILABLE
    );

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleException(final Exception ex) {
        log.error(ex.getMessage(), ex);
        ErrorCodes errorCode = Optional.ofNullable(ERROR_CODES_MAP.get(ex.getClass()))
                .orElse(ErrorCodes.UNKNOWN_SERVER_ERROR);
        return Mono.just(ResponseEntity.status(errorCode.getHttpStatus()).body(ErrorResponse.builder()
                .errorCode(errorCode)
                .message(ex.getMessage())
                .build()));
    }

    @Getter
    @Setter
    @Builder
    private static class ErrorResponse {
        private ErrorCodes errorCode;
        private String message;
    }
}
