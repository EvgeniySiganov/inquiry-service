package com.iprody.crm.inquiry_service;

import com.iprody.crm.inquiry_service.dto.customer.CustomerDto;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryUpdateDtoRequest;
import com.iprody.crm.inquiry_service.model.customer.ContactDetails;
import com.iprody.crm.inquiry_service.model.customer.Country;
import com.iprody.crm.inquiry_service.model.customer.Customer;
import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import com.iprody.crm.inquiry_service.model.inquiry.SourceType;
import com.iprody.crm.inquiry_service.model.inquiry.Status;
import com.iprody.crm.inquiry_service.model.manager.Manager;
import com.iprody.crm.inquiry_service.model.product.Product;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

public class TestUtils {
    private static final float PRODUCT_PRICE = 100.0f;
    private static final short DURATION = 1000;
    public static final UUID INQUIRY_GUID = UUID.randomUUID();
    public static final int AMOUNT_OF_ELEMENTS_PER_PAGE = 8;

    public static InquiryCreationDtoRequest createValidInquiryCreationDtoRq() {
        return InquiryCreationDtoRequest.builder()
                .productRefId("b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e")
                .managerRefId("e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a")
                .customerRefId("1")
                .source(SourceType.TG)
                .comment("this is a comment")
                .build();
    }

    public static InquiryUpdateDtoRequest createValidInquiryUpdateDtoRq() {
        return InquiryUpdateDtoRequest.builder()
                .managerRefId("e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a")
                .status(Status.PAID)
                .build();
    }

    public static InquiryDtoResponse createExpectedResponse() {
        return InquiryDtoResponse.builder()
                .guid(INQUIRY_GUID.toString())
                .productRefId("b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e")
                .customerRefId("1")
                .managerRefId("e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a")
                .source("TG")
                .status(Status.NEW)
                .comment("this is a comment")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    public static Inquiry createInquiry() {
        return Inquiry.builder()
                .guid(UUID.fromString(INQUIRY_GUID.toString()))
                .product(createProduct())
                .customer(createCustomer())
                .manager(createManager())
                .source("TG")
                .comment("this is a comment")
                .status(Status.NEW)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    public static Product createProduct() {
        return Product.builder()
                .guid(UUID.fromString("b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e"))
                .summary("Summary 1")
                .description("Description 1")
                .price(PRODUCT_PRICE)
                .currency("GBR")
                .duration(DURATION)
                .active(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    public static Customer createCustomer() {
        return Customer.builder()
                .id(1L)
                .name("Larisa")
                .surname("Konandoil")
                .country(createCountry())
                .contactDetail(createContactDetail())
                .profileRefId(1L)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    public static Mono<CustomerDto> createCustomerMono() {
        return Mono.fromSupplier(() -> CustomerDto.builder()
                .id(1L)
                .name("Proscovia")
                .surname("Pushkina")
                .country(createCountry())
                .contactDetails(createContactDetail())
                .profileRefId(1L)
                .build());
    }

    public static Country createCountry() {
        return Country.builder()
                .id(2)
                .name("PHP")
                .build();
    }

    public static ContactDetails createContactDetail() {
        return ContactDetails.builder()
                .id(2)
                .detail("Contact details 2")
                .build();
    }

    public static Manager createManager() {
        return Manager.builder()
                .guid(UUID.fromString("e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a"))
                .build();
    }
}
