package com.claimora.app.populator;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.dto.ClaimSubmittedEvent;
import com.claimora.app.entity.Claim;
import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.exception.InvalidClaimException;
import com.claimora.app.properties.ClaimoraProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ClaimPopulator {

    private final ClaimoraProperties claimoraProperties;

    public ClaimPopulator(ClaimoraProperties claimoraProperties) {
        this.claimoraProperties = claimoraProperties;
    }

    public Claim claimRequestToClaimConverter(ClaimRequest request) {
        if (request.getClaimAmount().compareTo(claimoraProperties.getMaxClaimAmount()) > 0)
            throw new InvalidClaimException("claim amount exceeds " + claimoraProperties.getMaxClaimAmount());
        Claim claim = new Claim();
        claim.setClaimAmount(request.getClaimAmount());
        claim.setClaimType(request.getClaimType());
        claim.setClaimantName(request.getClaimantName());
        claim.setPolicyNumber(request.getPolicyNumber());
        claim.setStatus(determineInitialStatus(request.getClaimAmount()));
        claim.setDescription(request.getDescription());
        return claim;
    }

    public ClaimResponse claimToClaimResponseConverter(Claim claim) {
        ClaimResponse response = new ClaimResponse();
        response.setClaimId(claim.getId());
        response.setStatus(claim.getStatus());
        response.setPolicyNumber(claim.getPolicyNumber());
        response.setSubmittedAt(claim.getCreatedAt());
        response.setExpectedReviewDate(
                claim.getCreatedAt().plusDays(claimoraProperties.getReviewSlaDays()));
        response.setDocuments(
                ClaimDocumentPopulator.claimDocumentToClaimDocumentResponseConverter(
                        claim.getDocuments()));
        return response;
    }

    private ClaimStatus determineInitialStatus(BigDecimal claimAmount) {
        return claimAmount.compareTo(
                claimoraProperties.getAutoApproveThreshold()) <= 0 ?
                ClaimStatus.APPROVED :
                ClaimStatus.SUBMITTED;
    }

    public ClaimSubmittedEvent claimToClaimSubmittedEventConverter(Claim claim) {
        return ClaimSubmittedEvent.builder()
                .claimId(claim.getId())
                .policyNumber(claim.getPolicyNumber())
                .claimAmount(claim.getClaimAmount())
                .claimType(claim.getClaimType())
                .submittedAt(claim.getCreatedAt())
                .submittedBy(claim.getCreatedBy())
                .build();
    }
}
