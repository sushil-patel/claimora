package com.claimora.app.service;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface ClaimService {
    ClaimResponse submitClaim(@Valid ClaimRequest request);

    ClaimResponse getClaimById(Long id);

    List<ClaimResponse> getClaimsByPolicy(String policyNumber);
}
