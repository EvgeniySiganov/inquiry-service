package com.iprody.crm.inquiry_service.model.inquiry;

/**
 * Statuses for enquiries.
 */
public enum Status {
    /**
     * Inquiry has been created but not yet processed.
     */
    NEW,

    /**
     * Inquiry is in progress.
     */
    IN_PROGRESS,

    /**
     * Inquiry is in payment process.
     */
    PAYMENT,

    /**
     * Inquiry has been paid.
     */
    PAID,

    /**
     * Inquiry has been rejected.
     */
    REJECTED
}
