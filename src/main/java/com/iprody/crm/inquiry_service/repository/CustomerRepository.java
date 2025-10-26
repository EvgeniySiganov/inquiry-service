package com.iprody.crm.inquiry_service.repository;

import com.iprody.crm.inquiry_service.model.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
}
