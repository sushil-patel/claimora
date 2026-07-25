package com.claimora.app.populator;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.entity.Claim;
import com.claimora.app.enums.ClaimStatus;

public class ClaimPopulator {
    private ClaimPopulator() {
        /* This utility class should not be instantiated */
    }

    public static Claim claimRequestToClaimConverter(ClaimRequest request) {
        Claim claim = new Claim();
        claim.setClaimAmount(request.getClaimAmount());
        claim.setClaimType(request.getClaimType());
        claim.setClaimantName(request.getClaimantName());
        claim.setPolicyNumber(request.getPolicyNumber());
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setDescription(request.getDescription());
        return claim;
    }

    public static ClaimResponse claimToClaimResponseConverter(Claim claim) {
        ClaimResponse response = new ClaimResponse();
        response.setClaimId(claim.getId());
        response.setStatus(claim.getStatus());
        response.setPolicyNumber(claim.getPolicyNumber());
        response.setSubmittedAt(claim.getCreatedAt());
        response.setDocuments(
                ClaimDocumentPopulator.claimDocumentToClaimDocumentResponseConverter(
                        claim.getDocuments()));
        return response;
    }
}
