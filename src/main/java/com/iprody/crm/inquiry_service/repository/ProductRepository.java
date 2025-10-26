package com.iprody.crm.inquiry_service.repository;

import com.iprody.crm.inquiry_service.model.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
}
