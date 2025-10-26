package com.iprody.crm.inquiry_service.dto.customer;

import com.iprody.crm.inquiry_service.model.customer.ContactDetails;
import com.iprody.crm.inquiry_service.model.customer.Country;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for customer information.
 * <p>
 * This class is used to transfer customer data between different layers
 * of the application, such as controllers and services.
 * </p>
 */
@Builder
@Getter
@Setter
public class CustomerDto {

    /**
     * The id of the customer.
     */
    private Long id;
    /**
     * The first name of the customer.
     */
    private String name;

    /**
     * The last name (surname) of the customer.
     */
    private String surname;

    /**
     * The country of the customer.
     */
    private Country country;

    /**
     * The contact details of the customer, including phone and email.
     */
    private ContactDetails contactDetails;

    /**
     * The reference ID of the customer's profile.
     */
    private Long profileRefId;
}

