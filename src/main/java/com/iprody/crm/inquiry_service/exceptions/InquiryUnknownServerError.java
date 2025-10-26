package com.iprody.crm.inquiry_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR, code = HttpStatus.INTERNAL_SERVER_ERROR)
public class InquiryUnknownServerError extends RuntimeException {
    public InquiryUnknownServerError() {
        super("An error occurred while processing the request");
    }
    public InquiryUnknownServerError(final String message) {
        super(message);
    }
}
