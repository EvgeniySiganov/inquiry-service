package com.iprody.crm.inquiry_service.converter;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InquiryToInquiryDtoResponseConverter implements Converter<Inquiry, InquiryDtoResponse> {
    @Override
    public InquiryDtoResponse convert(final Inquiry source) {
        InquiryDtoResponse target = new InquiryDtoResponse();
        BeanUtils.copyProperties(source, target);
        target.setGuid(source.getGuid().toString());
        target.setProductRefId(source.getProduct().getGuid().toString());
        target.setCustomerRefId(source.getCustomer().getId().toString());
        target.setManagerRefId(source.getManager().getGuid().toString());
        return target;
    }
}
