package com.claimora.app.service;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.dto.PagedResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface ClaimService {
    ClaimResponse submitClaim(ClaimRequest request);

    ClaimResponse getClaimById(Long id);

    List<ClaimResponse> getClaimsByPolicy(String policyNumber);

    PagedResponse<ClaimResponse> getClaims(int page, int size, String sortBy);
}
