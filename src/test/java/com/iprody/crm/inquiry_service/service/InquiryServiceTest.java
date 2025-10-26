package com.iprody.crm.inquiry_service.service;

import com.iprody.crm.inquiry_service.client.CustomerClient;
import com.iprody.crm.inquiry_service.dto.customer.CustomerDto;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryUpdateDtoRequest;
import com.iprody.crm.inquiry_service.model.customer.Customer;
import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import com.iprody.crm.inquiry_service.repository.InquiryRepository;
import com.iprody.crm.inquiry_service.repository.ManagerRepository;
import com.iprody.crm.inquiry_service.repository.ProductRepository;
import com.iprody.crm.inquiry_service.repository.specification.InquirySpecificationRepository;
import com.iprody.crm.inquiry_service.service.specification.InquiryFilterSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.iprody.crm.inquiry_service.TestUtils.INQUIRY_GUID;
import static com.iprody.crm.inquiry_service.TestUtils.AMOUNT_OF_ELEMENTS_PER_PAGE;
import static com.iprody.crm.inquiry_service.TestUtils.createCustomer;
import static com.iprody.crm.inquiry_service.TestUtils.createCustomerMono;
import static com.iprody.crm.inquiry_service.TestUtils.createExpectedResponse;
import static com.iprody.crm.inquiry_service.TestUtils.createInquiry;
import static com.iprody.crm.inquiry_service.TestUtils.createManager;
import static com.iprody.crm.inquiry_service.TestUtils.createProduct;
import static com.iprody.crm.inquiry_service.TestUtils.createValidInquiryCreationDtoRq;
import static com.iprody.crm.inquiry_service.TestUtils.createValidInquiryUpdateDtoRq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InquiryServiceTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private InquirySpecificationRepository inquirySpecificationRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private ManagerRepository managerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ConversionService conversionService;

    @Mock
    private LmsKafkaProducerService kafkaProducerService;

    @InjectMocks
    private InquiryServiceImpl inquiryService;

    private InquiryCreationDtoRequest inquiryCreationDtoRequest;
    private InquiryUpdateDtoRequest inquiryUpdateDtoRequest;
    private Inquiry inquiry;
    private InquiryDtoResponse inquiryDtoResponse;

    @BeforeEach
    void setUp() {
        inquiryCreationDtoRequest = createValidInquiryCreationDtoRq();
        inquiryUpdateDtoRequest = createValidInquiryUpdateDtoRq();
        inquiry = createInquiry();
        inquiryDtoResponse = createExpectedResponse();
    }

    @Test
    void reactiveCreateInquiryShouldReturnMonoWithResponse() {
        when(conversionService.convert(eq(inquiryCreationDtoRequest), eq(Inquiry.class)))
                .thenReturn(inquiry);
        when(customerClient.fetchCustomer(any(Long.class)))
                .thenReturn(createCustomerMono());
        when(managerRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(createManager()));
        when(productRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(createProduct()));
        when(conversionService.convert(any(CustomerDto.class), eq(Customer.class)))
                .thenReturn(createCustomer());
        when(inquiryRepository.save(any(Inquiry.class)))
                .thenReturn(inquiry);
        when(conversionService.convert(eq(inquiry), eq(InquiryDtoResponse.class)))
                .thenReturn(inquiryDtoResponse);
        StepVerifier.create(inquiryService.createInquiry(inquiryCreationDtoRequest))
                .expectNextMatches(result -> result.getGuid().equals(inquiryDtoResponse.getGuid())
                        && result.getStatus().equals(inquiryDtoResponse.getStatus())
                        && result.getProductRefId().equals(inquiryDtoResponse.getProductRefId())
                        && result.getCustomerRefId().equals(inquiryDtoResponse.getCustomerRefId())
                        && result.getManagerRefId().equals(inquiryDtoResponse.getManagerRefId())
                        && result.getSource().equals(inquiryDtoResponse.getSource())
                ).verifyComplete();
    }

    @Test
    void updateInquiryShouldReturnMonoWithResponse() {
        when(inquiryRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(createInquiry()));
        when(managerRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(createManager()));
        when(inquiryRepository.save(any(Inquiry.class)))
                .thenReturn(inquiry);
        when(conversionService.convert(eq(inquiry), eq(InquiryDtoResponse.class)))
                .thenReturn(inquiryDtoResponse);
        StepVerifier.create(inquiryService.updateInquiry(inquiry.getGuid().toString(), inquiryUpdateDtoRequest))
                .expectNextMatches(result -> result.getManagerRefId().equals(inquiryDtoResponse.getManagerRefId())
                        && result.getStatus().equals(inquiryDtoResponse.getStatus())
                ).verifyComplete();
    }

    @Test
    void getInquiryShouldReturnMonoWithResponse() {
        when(inquiryRepository.findById(INQUIRY_GUID))
                .thenReturn(Optional.of(inquiry));
        when(conversionService.convert(eq(inquiry), eq(InquiryDtoResponse.class)))
                .thenReturn(inquiryDtoResponse);
        StepVerifier.create(inquiryService.getInquiryById(INQUIRY_GUID.toString()))
                .expectNextMatches(result ->
                        result.getGuid().equals(inquiryDtoResponse.getGuid())
                                && result.getStatus().equals(inquiryDtoResponse.getStatus())
                                && result.getProductRefId().equals(inquiryDtoResponse.getProductRefId())
                                && result.getCustomerRefId().equals(inquiryDtoResponse.getCustomerRefId())
                                && result.getManagerRefId().equals(inquiryDtoResponse.getManagerRefId())
                                && result.getSource().equals(inquiryDtoResponse.getSource())
                )
                .verifyComplete();
    }

    @Test
    void getAllInquiriesShouldReturnMonoWithResponse() {
        Pageable pageable = PageRequest.of(0, AMOUNT_OF_ELEMENTS_PER_PAGE);
        List<Inquiry> inquiries = List.of(inquiry);

        when(inquirySpecificationRepository.findAll(any(InquiryFilterSpecification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(inquiries));
        when(conversionService.convert(eq(inquiry), eq(InquiryDtoResponse.class)))
                .thenReturn(inquiryDtoResponse);

        Flux<InquiryDtoResponse> flux = inquiryService.getAllInquiries(
                pageable,
                inquiry.getStatus() != null ? inquiry.getStatus().toString() : null,
                inquiry.getCustomer() != null ? inquiry.getCustomer().getProfileRefId() : null,
                inquiry.getManager() != null ? inquiry.getManager().getGuid().toString() : null,
                inquiry.getProduct() != null ? inquiry.getProduct().getGuid().toString() : null
        );

        StepVerifier.create(flux.collectList())
                .expectNextMatches(list -> list.size() == inquiries.size()
                        && list.getFirst().getStatus().equals(inquiryDtoResponse.getStatus()))
                .verifyComplete();
    }

    @Test
    void deleteInquiryShouldDeleteInquiry() {
        when(inquiryRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(inquiry));
        doNothing().when(inquiryRepository).delete(any(Inquiry.class));
        Mono<Void> voidMono = inquiryService.deleteInquiryById(INQUIRY_GUID.toString());
        StepVerifier.create(voidMono)
                .verifyComplete();
        verify(inquiryRepository, times(1)).delete(any(Inquiry.class));

    }
}
