package com.iprody.crm.inquiry_service.repository;

import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InquiryRepository extends JpaRepository<Inquiry, UUID> {
}
