package com.iprody.crm.inquiry_service.service.specification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Getter
@Builder
public class Condition {
    private Comparison comparison;
    private Object value;
}
