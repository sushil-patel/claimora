package com.claimora.app.dto;

import com.claimora.app.enums.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResponse {
    private Long claimId;

    private String policyNumber;

    private ClaimStatus status;

    private LocalDateTime submittedAt;

    private String error;

    private ClaimDocumentResponse claimDocumentResponse;
}
