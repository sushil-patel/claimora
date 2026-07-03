package com.claimora.app.service;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.entity.Claim;
import com.claimora.app.populator.ClaimPopulator;
import com.claimora.app.repo.ClaimRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ClaimService {
    private ClaimRepository claimRepository;

    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    public ClaimResponse saveClaim(@Valid ClaimRequest request) {
        Claim claim = ClaimPopulator.claimRequestToClaimConverter(request);

        claim = claimRepository.save(claim);

        return ClaimPopulator.claimToClaimResponseConverter(claim);
    }

    private Long claimId;

    private String policyNumber;

    private String status;

    private LocalDateTime submittedAt;
}
