package com.iprody.crm.inquiry_service.service;

import com.iprody.crm.inquiry_service.client.CustomerClient;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryUpdateDtoRequest;
import com.iprody.crm.inquiry_service.exceptions.InquiryNotFoundException;
import com.iprody.crm.inquiry_service.exceptions.InquiryValidationException;
import com.iprody.crm.inquiry_service.model.customer.Customer;
import com.iprody.crm.inquiry_service.model.inquiry.Status;
import com.iprody.crm.inquiry_service.model.manager.Manager;
import com.iprody.crm.inquiry_service.model.product.Product;
import com.iprody.crm.inquiry_service.repository.specification.InquirySpecificationRepository;
import com.iprody.crm.inquiry_service.service.specification.Comparison;
import com.iprody.crm.inquiry_service.service.specification.Condition;
import com.iprody.crm.inquiry_service.service.specification.InquiryFilterSpecification;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import com.iprody.crm.inquiry_service.repository.InquiryRepository;
import com.iprody.crm.inquiry_service.repository.ManagerRepository;
import com.iprody.crm.inquiry_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.ConversionService;
import org.springframework.stereotype.Service;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class InquiryServiceImpl implements InquiryService {
    private final ConversionService conversionService;
    private final LmsKafkaProducerService lmsKafkaProducerService;

    private final InquiryRepository inquiryRepository;
    private final InquirySpecificationRepository inquirySpecificationRepository;
    private final ManagerRepository managerRepository;
    private final ProductRepository productRepository;

    private final CustomerClient customerClient;

    @Override
    public Mono<InquiryDtoResponse> createInquiry(final InquiryCreationDtoRequest inquiryCreationDtoRequest) {
        return Mono.zip(
                        Mono.fromCallable(() ->
                                productRepository.findById(UUID.fromString(inquiryCreationDtoRequest.getProductRefId()))
                                        .orElseThrow(() -> new InquiryValidationException("Product not found"))
                        ),
                        Mono.fromCallable(() ->
                                managerRepository.findById(UUID.fromString(inquiryCreationDtoRequest.getManagerRefId()))
                                        .orElseThrow(() -> new InquiryValidationException("Manager not found"))
                        ),
                        customerClient.fetchCustomer(Long.valueOf(inquiryCreationDtoRequest.getCustomerRefId()))
                                .switchIfEmpty(Mono.error(new InquiryValidationException("Customer not found")))
                                .mapNotNull(customerDto -> conversionService.convert(customerDto, Customer.class))
                ).map(tuple -> {
                    Product product = tuple.getT1();
                    Manager manager = tuple.getT2();
                    Customer customer = tuple.getT3();
                    Inquiry inquiry = conversionService.convert(inquiryCreationDtoRequest, Inquiry.class);
                    if (inquiry == null) {
                        throw new InquiryValidationException("Invalid inquiry");
                    }
                    inquiry.setProduct(product);
                    inquiry.setManager(manager);
                    inquiry.setCustomer(customer);
                    log.info("Inquiry before save: {}", inquiry);
                    return inquiry;
                })
                .publishOn(Schedulers.boundedElastic())
                .map(inquiryRepository::save)
                .mapNotNull(saved -> {
                    InquiryDtoResponse inquiryDtoResponse = conversionService.convert(saved, InquiryDtoResponse.class);
                    lmsKafkaProducerService.sendToLms(inquiryDtoResponse);
                    return inquiryDtoResponse;
                });
    }

    @Override
    public Mono<InquiryDtoResponse> updateInquiry(final String guid, final InquiryUpdateDtoRequest dto) {
        UUID uuid = UUID.fromString(guid);
        return Mono.just(uuid)
                .flatMap(id -> Mono.fromCallable(() -> inquiryRepository.findById(id)))
                .flatMap(optional -> optional
                        .map(Mono::just)
                        .orElseGet(() -> Mono.error(new InquiryValidationException("Inquiry not found with id: " + guid)))
                ).flatMap(inquiry -> {
                    Mono<Manager> managerMono = Mono.just(inquiry.getManager());
                    if (dto.getManagerRefId() != null) {
                        managerMono = Mono.fromCallable(() -> managerRepository
                                        .findById(UUID.fromString(dto.getManagerRefId())))
                                .flatMap(optional -> optional
                                        .map(Mono::just)
                                        .orElseGet(() -> Mono.error(new InquiryValidationException(
                                                "Manager not found with id: " + dto.getManagerRefId()))));
                    }
                    return managerMono.map(manager -> {
                        boolean isChanged = false;
                        if (dto.getStatus() != null && !dto.getStatus().equals(inquiry.getStatus())) {
                            try {
                                Status status = Status.valueOf(dto.getStatus().name());
                                inquiry.setStatus(status);
                                isChanged = true;
                                log.info("Status changed: {}", status);
                            } catch (IllegalArgumentException e) {
                                throw new InquiryValidationException("Status not found");
                            }
                        }
                        if (dto.getComment() != null && !dto.getComment().equals(inquiry.getComment())) {
                            inquiry.setComment(dto.getComment());
                            isChanged = true;
                            log.info("Comment changed: {}", dto.getComment());
                        }
                        if (!dto.getManagerRefId().equals(manager.getGuid().toString())) {
                            inquiry.setManager(manager);
                            isChanged = true;
                            log.info("Manager changed: {}", manager);
                        }
                        return isChanged ? inquiryRepository.save(inquiry) : inquiry;
                    });
                })
                .mapNotNull(saved -> {
                    log.info("Inquiry after save: {}", saved);
                    InquiryDtoResponse inquiryDtoResponse = conversionService.convert(saved, InquiryDtoResponse.class);
                    lmsKafkaProducerService.sendToLms(inquiryDtoResponse);
                    return inquiryDtoResponse;
                });
    }

    @Override
    public Mono<InquiryDtoResponse> getInquiryById(final String guid) {
        return Mono.fromCallable(() -> UUID.fromString(guid))
                .flatMap(id ->
                        Mono.fromCallable(() -> inquiryRepository.findById(id)
                                .map(inquiry ->
                                        Optional.ofNullable(conversionService
                                                        .convert(inquiry, InquiryDtoResponse.class))
                                                .orElseThrow(() -> new InquiryValidationException(
                                                        "Cannot convert inquiry to " + InquiryDtoResponse.class))
                                ).orElseThrow(() ->
                                        new InquiryNotFoundException("Inquiry not found with id: " + guid))))
                .doOnNext(inquiryDtoRs -> log.info("Inquiry found: {}", inquiryDtoRs))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<InquiryDtoResponse> getAllInquiries(
            final Pageable pageable,
            final String status,
            final Long customerId,
            final String managerGuid,
            final String productGuid
    ) {
        return Flux.defer(() -> {
                    var conditions = Stream.of(
                                    Optional.ofNullable(status)
                                            .filter(s -> !s.isEmpty())
                                            .map(s -> Condition
                                                    .builder().comparison(Comparison.STATUS).value(status).build()),
                                    Optional.ofNullable(customerId)
                                            .filter(s -> s != 0)
                                            .map(s -> Condition
                                                    .builder().comparison(Comparison.CUSTOMER).value(customerId).build()),
                                    Optional.ofNullable(managerGuid)
                                            .filter(s -> !s.isEmpty())
                                            .map(s -> Condition
                                                    .builder().comparison(Comparison.MANAGER).value(managerGuid).build()),
                                    Optional.ofNullable(productGuid)
                                            .filter(s -> !s.isEmpty())
                                            .map(s -> Condition
                                                    .builder().comparison(Comparison.PRODUCT).value(productGuid).build())
                            ).flatMap(Optional::stream)
                            .toList();
                    var filter = new InquiryFilterSpecification();
                    conditions.forEach(filter::addCondition);
                    var inquiries = inquirySpecificationRepository.findAll(filter, pageable);
                    List<InquiryDtoResponse> inquiryDtoResponses = inquiries.stream()
                            .map(i -> conversionService.convert(i, InquiryDtoResponse.class))
                            .filter(Objects::nonNull)
                            .toList();
                    return Flux.fromIterable(inquiryDtoResponses);
                }).doOnNext(inquiryDtoRs ->
                        log.info("getAllInquiries::find inquiry {}", inquiryDtoRs))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> deleteInquiryById(final String guid) {
        return Mono.fromCallable(() -> UUID.fromString(guid))
                .flatMap(id -> Mono.justOrEmpty(inquiryRepository.findById(id))
                        .switchIfEmpty(Mono.error(() ->
                                new InquiryNotFoundException("Inquiry not found with id: " + guid))))
                .doOnNext(inquiryRepository::delete)
                .doOnNext(inquiry -> log.info("deleteInquiryById::inquiry was deleted with guid {}", guid))
                .then()
                .subscribeOn(Schedulers.boundedElastic());
    }
}
