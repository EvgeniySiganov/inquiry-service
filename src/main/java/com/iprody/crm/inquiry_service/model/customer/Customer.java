package com.iprody.crm.inquiry_service.model.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;

/**
 * Represents a customer who has inquired about a product at least once.
 *
 * <p>This entity stores customer details primarily used for communication
 * purposes. While this data isn't completely static, it changes relatively
 * infrequently. Customers cannot modify this data directly; any changes must
 * be requested through a manager. This information is typically needed when
 * managers perform operations on inquiries (status changes, decisions,
 * purchase arrangements, etc.).
 *
 * <p>When a customer purchases a product, this information should be
 * propagated to the User Profile system - an abstract storage for all users
 * in the system (including customers who bought products, managers, and
 * administrators).
 */
@Entity
@Table(name = "customer")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Customer {

    /**
     * Unique identifier for the customer.
     */
    @Id
    private Long id;

    /**
     * Customer's first name.
     */
    private String name;

    /**
     * Customer's last name.
     */
    private String surname;

    /**
     * Reference to the customer's country code.
     */
    @ManyToOne
    @JoinColumn(name = "country_code_id", referencedColumnName = "id")
    private Country country;

    /**
     * Reference to the customer's contact details.
     */
    @OneToOne
    @JoinColumn(name = "contact_details_id", referencedColumnName = "id")
    private ContactDetails contactDetail;

    /**
     * Reference to the customer's profile in User Profile system.
     */
    private Long profileRefId;

    /**
     * Timestamp when the customer was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false,
            columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;

    /**
     * Timestamp when the customer was last updated.
     */
    private Instant updatedAt;
}
