package com.claimora.app.dto;

import com.claimora.app.entity.ClaimDocument;
import com.claimora.app.enums.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long claimId;

    private String policyNumber;

    private ClaimStatus status;

    private LocalDateTime submittedAt;

    private LocalDateTime expectedReviewDate;

    private List<ClaimDocumentResponse> documents;
}
