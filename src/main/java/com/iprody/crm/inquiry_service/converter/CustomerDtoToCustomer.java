package com.iprody.crm.inquiry_service.converter;

import com.iprody.crm.inquiry_service.dto.customer.CustomerDto;
import com.iprody.crm.inquiry_service.model.customer.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerDtoToCustomer implements Converter<CustomerDto, Customer> {

    @Override
    public Customer convert(final CustomerDto source) {
        Customer customer = new Customer();
        BeanUtils.copyProperties(source, customer);
        return customer;
    }
}
