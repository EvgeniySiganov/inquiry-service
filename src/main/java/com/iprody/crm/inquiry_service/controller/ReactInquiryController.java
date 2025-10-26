package com.iprody.crm.inquiry_service.controller;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryUpdateDtoRequest;
import com.iprody.crm.inquiry_service.service.InquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/inquiry")
@RequiredArgsConstructor
@Tag(name = "Inquiries", description = "Inquiry management APIs")
public class ReactInquiryController {
    private static final int MINIMUM_ELEMENTS_PER_PAGE = 1;
    private static final int MAXIMUM_ELEMENTS_PER_PAGE = 200;

    private final InquiryService inquiryService;

    @Operation(summary = "Creating of the inquiry",
            description = "Creates a new product inquiry with the given details")
    @ApiResponse(responseCode = "201", description = "Inquiry created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "424", description = "Third-party service isn't available")
    @ApiResponse(responseCode = "500", description = "Unknown inner exception")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<InquiryDtoResponse>> createInquiry(
            @RequestBody @Valid final InquiryCreationDtoRequest inquiryCreationDtoRequest) {
        return inquiryService.createInquiry(inquiryCreationDtoRequest)
                .map(dto -> ResponseEntity.created(URI.create("/" + dto.getGuid()))
                        .body(dto));
    }

    @Operation(summary = "Updating of the inquiry",
            description = "Updating an existing inquiry with the given details")
    @ApiResponse(responseCode = "200", description = "Inquiry updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "424", description = "Third-party service isn't available")
    @ApiResponse(responseCode = "500", description = "Unknown inner exception")
    @PutMapping("{id}")
    public Mono<ResponseEntity<InquiryDtoResponse>> updateInquiry(
            @RequestBody @Valid final InquiryUpdateDtoRequest inquiryUpdateDtoRequest, @PathVariable final String id) {
        return inquiryService.updateInquiry(id, inquiryUpdateDtoRequest)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get inquiry by GUID",
            description = "Getting an existing inquiry with the given GUID")
    @ApiResponse(responseCode = "200", description = "Inquiry was received successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "424", description = "Third-party service isn't available")
    @ApiResponse(responseCode = "500", description = "Unknown inner exception")
    @GetMapping("{id}")
    public Mono<ResponseEntity<InquiryDtoResponse>> getInquiryById(@PathVariable final String id) {
        return inquiryService.getInquiryById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get all inquiries",
            description = "Getting enquiries with filtration and sorting")
    @ApiResponse(responseCode = "200", description = "Inquiry was received successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "424", description = "Third-party service isn't available")
    @ApiResponse(responseCode = "500", description = "Unknown inner exception")
    @GetMapping
    public Flux<InquiryDtoResponse> getAllInquiries(
            @Parameter(name = "pages", description = "from 0")
            @RequestParam(defaultValue = "0") @PositiveOrZero final int pages,

            @Parameter(name = "elementsPerPage", description = "from 1 to 200")
            @RequestParam(defaultValue = "10")
            @Min(value = MINIMUM_ELEMENTS_PER_PAGE) @Max(value = MAXIMUM_ELEMENTS_PER_PAGE) final int elementsPerPage,

            @Parameter(name = "status", description = "filtration by status")
            @RequestParam(required = false) final String status,

            @Parameter(name = "customerId", description = "filtration by customer")
            @RequestParam(required = false) final Long customerId,

            @Parameter(name = "managerGuid", description = "filtration by manager")
            @RequestParam(required = false) final String managerGuid,

            @Parameter(name = "productGuid", description = "filtration by product")
            @RequestParam(required = false) final String productGuid,

            @Parameter(name = "sorting by createdAt or status")
            @RequestParam(required = false, defaultValue = "createdAt") final String sortBy,

            @Parameter(name = "type of sorting (desc, asc)")
            @RequestParam(required = false, defaultValue = "desc") final String sortOrder) {
        Pageable pageable = PageRequest.of(pages, elementsPerPage,
                sortOrder.equals("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending());
        return inquiryService.getAllInquiries(pageable, status, customerId, managerGuid, productGuid);
    }

    @Operation(summary = "Delete inquiry by GUID",
            description = "Delete inquiry by GUID, or else throw exception if not found")
    @ApiResponse(responseCode = "200", description = "Inquiry was received successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "424", description = "Third-party service isn't available")
    @ApiResponse(responseCode = "500", description = "Unknown inner exception")
    @DeleteMapping("{id}")
    public Mono<ResponseEntity<Void>> deleteInquiryById(@PathVariable final String id) {
        return inquiryService.deleteInquiryById(id)
                .map(ResponseEntity::ok);
    }
}
