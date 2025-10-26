package com.iprody.crm.inquiry_service.model.inquiry;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Source from where inquiry originated")
public enum SourceType {
    TG,
    EMAIL,
    WHATSAPP,
    WEBSITE,
    CALL,
    OTHER
}
