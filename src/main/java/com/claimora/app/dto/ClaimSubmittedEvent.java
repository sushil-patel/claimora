package com.claimora.app.dto;

import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.enums.ClaimType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimSubmittedEvent {
    private Long claimId;

    private String policyNumber;

    private BigDecimal claimAmount;

    private ClaimType claimType;

    private LocalDateTime submittedAt;

    private String submittedBy;
}
