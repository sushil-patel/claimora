package com.claimora.app.dto;

import com.claimora.app.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimDocumentRequest {
    @NotNull(message = "Document Type is required")
    private DocumentType documentType;

    @NotBlank(message = "Document Url is required")
    private String documentUrl;
}
