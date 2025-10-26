package com.iprody.crm.inquiry_service.dto.inquiry;

import com.iprody.crm.inquiry_service.model.inquiry.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Schema(description = "Inquiry DTO for creating response")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InquiryDtoResponse {

    @Schema(name = "GUID",
            description = "Unique identifier for the inquiry.")
    private String guid;

    @Schema(name = "productRefId",
            description = "Reference to the product associated with this inquiry.")
    private String productRefId;

    @Schema(name = "customerRefId",
            description = "Reference to the customer who made this inquiry.")
    private String customerRefId;

    @Schema(name = "managerRefId",
            description = "Reference to the manager assigned to this inquiry.")
    private String managerRefId;

    @Schema(name = "source",
            description = "Source from where the inquiry originated.")
    private String source;

    @Schema(name = "comment",
            description = "Customer's comments describing their needs.")
    private String comment;

    @Schema(name = "status",
            description = "Current status of the inquiry.")
    private Status status;

    @Schema(name = "note",
            description = "Internal notes added by the manager during processing.")
    private String note;

    @Schema(name = "createdAt",
            description = "Timestamp when the inquiry was created.")
    private Instant createdAt;

    @Schema(name = "updatedAt",
            description = "Timestamp when the inquiry was last updated.")
    private Instant updatedAt;
}
