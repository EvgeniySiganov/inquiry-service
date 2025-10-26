package com.iprody.crm.inquiry_service.service;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryUpdateDtoRequest;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


/**
 * Service for working with inquiries.
 */
public interface InquiryService {

    /**
     * Create a new inquiry.
     *
     * @param inquiryCreationDtoRequest information for inquiry for creating
     * @return InquiryDtoRs created inquiry information
     */
    Mono<InquiryDtoResponse> createInquiry(InquiryCreationDtoRequest inquiryCreationDtoRequest);

    /**
     *
     * Update a new inquiry.
     *
     * @param guid id of the inquiry for updating
     * @param inquiryUpdateDtoRequest information for inquiry for updating
     * @return InquiryDtoRs updated inquiry information
     */
    Mono<InquiryDtoResponse> updateInquiry(String guid, InquiryUpdateDtoRequest inquiryUpdateDtoRequest);

    /**
     *
     * Update a new inquiry.
     *
     * @param guid id of the inquiry for updating
     * @return InquiryDtoRs inquiry information
     */
    Mono<InquiryDtoResponse> getInquiryById(String guid);


    /**
     * Return all inquiries with filtration and sorting.
     * @param pageable setting of pagination
     * @param status filter by status
     * @param customerId filter by customer
     * @param managerGuid filter by manager
     * @param productGuid filter by product
     * @return list of inquiries
     */
    Flux<InquiryDtoResponse> getAllInquiries(
            Pageable pageable, String status, Long customerId, String managerGuid, String productGuid);

    /**
     * Delete inquiry by GUID.
     * @param guid the identification of the inquiry
     * @return Void
     */
    Mono<Void> deleteInquiryById(String guid);
}
