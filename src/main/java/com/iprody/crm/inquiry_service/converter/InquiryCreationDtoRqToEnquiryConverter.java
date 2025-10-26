package com.iprody.crm.inquiry_service.converter;


import com.iprody.crm.inquiry_service.dto.inquiry.InquiryCreationDtoRequest;
import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import com.iprody.crm.inquiry_service.model.inquiry.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InquiryCreationDtoRqToEnquiryConverter implements Converter<InquiryCreationDtoRequest, Inquiry> {
    @Override
    public Inquiry convert(final InquiryCreationDtoRequest source) {
        Inquiry inquiry = new Inquiry();
        BeanUtils.copyProperties(source, inquiry);
        inquiry.setGuid(UUID.randomUUID());
        inquiry.setSource(source.getSource().toString());
        inquiry.setStatus(Status.NEW);
        Instant nowUtc = Instant.now();
        inquiry.setCreatedAt(nowUtc);
        inquiry.setUpdatedAt(nowUtc);
        return inquiry;
    }
}
