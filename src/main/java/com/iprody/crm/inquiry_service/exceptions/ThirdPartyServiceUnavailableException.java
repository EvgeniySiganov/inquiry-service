package com.iprody.crm.inquiry_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.FAILED_DEPENDENCY, code = HttpStatus.FAILED_DEPENDENCY)
public class ThirdPartyServiceUnavailableException extends RuntimeException {
    public ThirdPartyServiceUnavailableException() {
        super("Third party service unavailable");
    }
    public ThirdPartyServiceUnavailableException(final String message) {
        super(message);
    }
}
