package com.iprody.crm.inquiry_service.model.product;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a product that can be purchased by customers.
 *
 * <p>Any purchase may be made in any possible country with different language
 * support. Hence, internationalization (i18n) is crucial part of every single
 * product. Because of that product.summary and product.description attributes
 * represent keys based on which corresponding translations will be applied.
 *
 * <p>A duration defines how long a specific product will be valid for a
 * customer, measured in days. Supported durations include: 1-day, 30-days,
 * 60-days, and 90-days.
 *
 * <p>Currency must follow ISO 4217 standard.
 */
@Entity
@Table(name = "product")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Product {

    /**
     * Unique identifier for the product.
     */
    @Id
    private UUID guid;

    /**
     * Summary of the product (translation key).
     */
    private String summary;

    /**
     * Detailed description of the product (translation key).
     */
    private String description;

    /**
     * Price of the product.
     */
    private Float price;

    /**
     * Currency code following ISO 4217.
     */
    private String currency;

    /**
     * Duration of product validity in days.
     */
    private Short duration;

    /**
     * Flag indicating if the product is active.
     */
    private Boolean active;

    /**
     * Timestamp when the product was created.
     */
    private Instant createdAt;

    /**
     * Timestamp when the product was last updated.
     */
    private Instant updatedAt;
}
