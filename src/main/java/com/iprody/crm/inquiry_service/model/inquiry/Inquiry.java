package com.iprody.crm.inquiry_service.model.inquiry;

import com.iprody.crm.inquiry_service.model.customer.Customer;
import com.iprody.crm.inquiry_service.model.manager.Manager;
import com.iprody.crm.inquiry_service.model.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Inquiry hold references to product, customer and manager it relates to.
 * A manager is a responsible person for processing one or more assigned to
 * him/her inquiries. A comment is a part of an inbound inquiry that specifies
 * customer desires. Any customer does not know directly about a manager that
 * serves the inquiry. A note is data that a manager can put to an inquiry
 * while processing it.
 *
 * <p>Statuses: NEW, IN_PROGRESS, PAYMENT, PAID, REJECTED.
 *
 * <p>Internationalization (i18n) is crucial part of any entity in CRM. Because
 * of that status attribute represents a key based on what a corresponding
 * translation will be applied.
 */
@Entity
@Table(name = "inquiry")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Inquiry {

    /**
     * Unique identifier for the inquiry.
     */
    @Id
    private UUID guid;

    /**
     * Reference to the product associated with this inquiry.
     */
    @ManyToOne
    @JoinColumn(name = "product_ref_id", referencedColumnName = "guid")
    private Product product;

    /**
     * Reference to the customer who made this inquiry.
     */
    @ManyToOne
    @JoinColumn(name = "customer_ref_id")
    private Customer customer;

    /**
     * Reference to the manager assigned to this inquiry.
     */
    @ManyToOne
    @JoinColumn(name = "manager_ref_id")
    private Manager manager;

    /**
     * Source from where the inquiry originated.
     */
    private String source;

    /**
     * Customer's comments describing their needs.
     */
    private String comment;

    /**
     * Current status of the inquiry.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "inquiry_status")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private Status status;

    /**
     * Internal notes added by the manager during processing.
     */
    private String note;

    /**
     * Timestamp when the inquiry was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false,
            columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;

    /**
     * Timestamp when the inquiry was last updated.
     */
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant updatedAt;
}
