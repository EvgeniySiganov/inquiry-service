package com.iprody.crm.inquiry_service.client;

import com.iprody.crm.inquiry_service.dto.customer.CustomerDto;
import com.iprody.crm.inquiry_service.exceptions.InquiryNotFoundException;
import com.iprody.crm.inquiry_service.exceptions.ThirdPartyServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final WebClient webClient;

    public Mono<CustomerDto> fetchCustomer(final Long id) {
        return webClient.get()
                .uri("/get/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatus.NOT_FOUND::equals,
                        clientResponse -> Mono.error(new InquiryNotFoundException("Not found customer with id: " + id)))
                .onStatus(HttpStatusCode::is5xxServerError,
                        clientResponse -> Mono.error(new ThirdPartyServiceUnavailableException("Customer service down")))
                .bodyToMono(CustomerDto.class);
    }
}
