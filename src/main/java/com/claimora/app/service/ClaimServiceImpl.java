package com.claimora.app.service;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.entity.Claim;
import com.claimora.app.entity.Policy;
import com.claimora.app.exception.ClaimNotFoundException;
import com.claimora.app.populator.ClaimPopulator;
import com.claimora.app.populator.PolicyPopulator;
import com.claimora.app.repo.ClaimRepository;
import com.claimora.app.repo.PolicyRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimServiceImpl implements ClaimService {
    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;

    public ClaimServiceImpl(ClaimRepository claimRepository, PolicyRepository policyRepository) {
        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
    }

    @Transactional
    public ClaimResponse submitClaim(@Valid ClaimRequest request) {
        Claim claim = ClaimPopulator.claimRequestToClaimConverter(request);
        Policy policy = policyRepository.findByPolicyNumber(request.getPolicyNumber());
        if (policy == null) {
            policy = PolicyPopulator.claimToPolicy(claim);
        }
        claim = claimRepository.save(claim);
        policy.setTotalClaims(policy.getTotalClaims() + 1);
        policyRepository.save(policy);
        return ClaimPopulator.claimToClaimResponseConverter(claim);
    }

    @Override
    public ClaimResponse getClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() ->
                        new ClaimNotFoundException(id));
        return ClaimPopulator.claimToClaimResponseConverter(claim);
    }

    @Override
    public List<ClaimResponse> getClaimsByPolicy(String policyNumber) {
        return claimRepository.findByPolicyNumber(policyNumber)
                .stream()
                .map(ClaimPopulator::claimToClaimResponseConverter)
                .toList();
    }
}
