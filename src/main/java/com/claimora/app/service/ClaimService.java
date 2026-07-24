package com.claimora.app.service;

import com.claimora.app.dto.*;
import jakarta.validation.Valid;

import java.util.List;

public interface ClaimService {
    ClaimResponse submitClaim(ClaimRequest request);

    ClaimResponse getClaimById(Long id);

    List<ClaimResponse> getClaimsByPolicy(String policyNumber);

    PagedResponse<ClaimResponse> getClaims(int page, int size, String sortBy);

    List<ClaimDocumentResponse> submitClaimDocuments(@Valid List<ClaimDocumentRequest> requests, Long claimId);
}
