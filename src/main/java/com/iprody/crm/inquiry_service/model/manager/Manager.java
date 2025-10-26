package com.iprody.crm.inquiry_service.model.manager;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

/**
 * Manager.
 */
@Entity
@Table(name = "manager")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Manager {

    /**
     * Unique identifier for the manager.
     */
    @Id
    private UUID guid;
}
