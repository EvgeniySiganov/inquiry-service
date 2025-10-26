package com.iprody.crm.inquiry_service.model.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Contact detail.
 */
@Entity
@Table(name = "contact_details")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class ContactDetails {

    /**
     * Unique identifier for the contact detail.
     */
    @Id
    private Integer id;

    /**
     * Contact detail.
     */
    private String detail;
}
