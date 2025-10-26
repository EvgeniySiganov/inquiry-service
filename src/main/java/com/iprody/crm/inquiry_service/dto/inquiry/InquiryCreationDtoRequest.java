package com.iprody.crm.inquiry_service.dto.inquiry;

import com.iprody.crm.inquiry_service.model.inquiry.SourceType;
import com.iprody.crm.inquiry_service.validation.ValidUUID;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Schema(description = "Inquiry DTO for creating request")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InquiryCreationDtoRequest {

    private static final int MAX_LENGTH = 500;

    @Schema(name = "productRefId",
            description = "Reference to the product associated with this inquiry.",
            example = "b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e")
    @ValidUUID
    @NotBlank
    private String productRefId;

    @Schema(name = "managerRefId",
            description = "Reference to the manager who work with the inquiry",
            example = "e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a")
    @NotBlank
    @ValidUUID
    private String managerRefId;

    @NotBlank
    @Schema(name = "customerRefId",
            description = "Reference to the customer who made this inquiry.",
            example = "1")
    private String customerRefId;

    @NotNull
    @Schema(description = "Source from where the inquiry originated.")
    private SourceType source;

    @Size(max = MAX_LENGTH, message = "Comment must be at most 500 characters long")
    @Schema(name = "comment",
            description = "Manager's comments describing their needs.",
            example = "ASAP!!")
    private String comment;
}
