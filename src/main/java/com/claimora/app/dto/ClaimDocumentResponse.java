package com.claimora.app.dto;

import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimDocumentResponse {
    private Long documentId;

    private DocumentType documentType;

    private LocalDateTime modifiedAt;
}
