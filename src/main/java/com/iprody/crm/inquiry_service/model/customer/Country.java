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
 * Country.
 */
@Entity
@Table(name = "country")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Country {

    /**
     * Unique identifier for the country.
     */
    @Id
    private Integer id;

    /**
     * Country name.
     */
    private String name;
}
