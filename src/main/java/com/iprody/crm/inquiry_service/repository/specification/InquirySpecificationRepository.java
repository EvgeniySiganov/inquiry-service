package com.iprody.crm.inquiry_service.repository.specification;

import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface InquirySpecificationRepository
        extends JpaRepository<Inquiry, UUID>, JpaSpecificationExecutor<Inquiry> {
}
