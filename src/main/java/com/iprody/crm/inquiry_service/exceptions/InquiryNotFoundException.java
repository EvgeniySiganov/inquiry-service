package com.iprody.crm.inquiry_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND, code = HttpStatus.NOT_FOUND)
public class InquiryNotFoundException extends RuntimeException {
    public InquiryNotFoundException() {
        super("Inquiry Not Found");
    }
    public InquiryNotFoundException(final String message) {
        super(message);
    }
}
