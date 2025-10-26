package com.iprody.crm.inquiry_service.repository;

import com.iprody.crm.inquiry_service.model.manager.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ManagerRepository extends JpaRepository<Manager, UUID> {
}
