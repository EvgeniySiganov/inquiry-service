package com.iprody.crm.inquiry_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST, code = HttpStatus.BAD_REQUEST)
public class InquiryValidationException extends RuntimeException {
    public InquiryValidationException() {
        super("The inquiry hasn't been validated");
    }
    public InquiryValidationException(final String message) {
        super(message);
    }
}
