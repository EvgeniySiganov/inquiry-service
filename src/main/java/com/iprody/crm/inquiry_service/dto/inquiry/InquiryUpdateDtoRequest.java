package com.iprody.crm.inquiry_service.dto.inquiry;

import com.iprody.crm.inquiry_service.model.inquiry.Status;
import com.iprody.crm.inquiry_service.validation.ValidUUID;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "Inquiry DTO for updating request")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InquiryUpdateDtoRequest {

    private static final int MAX_LENGTH = 500;

    @Schema(name = "status",
            description = "New status for updating",
            example = "IN_PROGRESS")
    private Status status;

    @ValidUUID
    @Schema(name = "managerRefId",
            description = "Reference to the manager who work with the inquiry",
            example = "e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a")
    private String managerRefId;

    @Size(max = MAX_LENGTH, message = "Comment must be at most 500 characters long")
    @Schema(name = "comment",
            description = "Manager's comments describing their needs.",
            example = "ASAP!!")
    private String comment;
}
