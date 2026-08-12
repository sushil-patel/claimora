package com.claimora.app.service;

import com.claimora.app.dto.*;
import com.claimora.app.projection.ClaimSummary;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ClaimService {
    ClaimResponse submitClaim(ClaimRequest request);

    ClaimResponse getClaimById(Long id);

    List<ClaimResponse> getClaimsByPolicy(String policyNumber);

    PagedResponse<ClaimResponse> getClaims(int page, int size, String sortBy);

    List<ClaimDocumentResponse> submitClaimDocuments(@Valid List<ClaimDocumentRequest> requests, Long claimId);

    List<ClaimSummary> findAllProjectedBy();

    ClaimResponse deleteClaimById(Long id);

    boolean isOwner(Long claimId, String username);

    ClaimResponse approveClaim(Long id);
}
