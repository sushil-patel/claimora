package com.claimora.app.service;

import com.claimora.app.dto.*;
import com.claimora.app.entity.Claim;
import com.claimora.app.entity.ClaimDocument;
import com.claimora.app.entity.Policy;
import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.exception.ClaimNotFoundException;
import com.claimora.app.exception.InvalidClaimException;
import com.claimora.app.kafka.ClaimEventProducer;
import com.claimora.app.populator.ClaimDocumentPopulator;
import com.claimora.app.populator.ClaimPopulator;
import com.claimora.app.populator.PolicyPopulator;
import com.claimora.app.projection.ClaimSummary;
import com.claimora.app.repo.ClaimDocumentRepository;
import com.claimora.app.repo.ClaimRepository;
import com.claimora.app.repo.PolicyRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service("claimService")
public class ClaimServiceImpl implements ClaimService {
    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final ClaimDocumentRepository claimDocumentRepository;
    private final ClaimPopulator claimPopulator;
    private final ClaimEventProducer eventProducer;

    private static final Set<String> ALLOWED_SORTS = Set.of(
            "createdAt",
            "modifiedAt",
            "claimAmount",
            "policyNumber",
            "status"
    );

    public ClaimServiceImpl(
            ClaimRepository claimRepository,
            PolicyRepository policyRepository,
            ClaimDocumentRepository claimDocumentRepository,
            ClaimPopulator claimPopulator, ClaimEventProducer eventProducer) {

        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
        this.claimDocumentRepository = claimDocumentRepository;
        this.claimPopulator = claimPopulator;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public ClaimResponse submitClaim(ClaimRequest request) {
        Claim claim = claimPopulator.claimRequestToClaimConverter(request);
        Policy policy = policyRepository.findByPolicyNumber(request.getPolicyNumber());
        if (policy == null) {
            policy = PolicyPopulator.claimToPolicy(claim);
        }
        claim = claimRepository.save(claim);

        ClaimSubmittedEvent event =
                claimPopulator.claimToClaimSubmittedEventConverter(claim);
        eventProducer.publishClaimSubmitted(event);

        policy.setTotalClaims(policy.getTotalClaims() + 1);
        policyRepository.save(policy);
        return claimPopulator.claimToClaimResponseConverter(claim);
    }

    public List<ClaimDocumentResponse> submitClaimDocuments(List<ClaimDocumentRequest> requests, Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() ->
                        new ClaimNotFoundException(id));

        List<ClaimDocument> claimDocuments = ClaimDocumentPopulator.
                claimDocumentRequestToClaimDocumentConverter(requests, claim);

        claimDocuments = claimDocumentRepository.saveAll(claimDocuments);

        return ClaimDocumentPopulator.claimDocumentToClaimDocumentResponseConverter(claimDocuments);
    }

    @Override
    public List<ClaimSummary> findAllProjectedBy() {
        return claimRepository.findAllProjectedBy();
    }

    @Override
    @Transactional
    @CacheEvict(value = "claims", key = "#id")
    public ClaimResponse deleteClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() ->
                        new ClaimNotFoundException(id));
        ClaimResponse response = claimPopulator.claimToClaimResponseConverter(claim);
        claimDocumentRepository.softDeleteByClaimId(id);
        claimRepository.softDeleteById(id);
        return response;
    }

    @Override
    @Cacheable(value = "claims", key = "#id")
    public ClaimResponse getClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() ->
                        new ClaimNotFoundException(id));
        return claimPopulator.claimToClaimResponseConverter(claim);
    }

    @Override
    public List<ClaimResponse> getClaimsByPolicy(String policyNumber) {
        return claimRepository.findByPolicyNumber(policyNumber)
                .stream()
                .map(claimPopulator::claimToClaimResponseConverter)
                .toList();
    }

    @Override
    public PagedResponse<ClaimResponse> getClaims(int page, int size, String sortBy) {
        if (!ALLOWED_SORTS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());

        Page<Long> idPage = claimRepository.findClaimIds(pageable);

        if (idPage.isEmpty())
            return new PagedResponse<>(Collections.emptyList(), page, size, 0,0,true);

        List<Claim> claims = claimRepository.findAllWithDocumentsByIds(idPage.getContent(), pageable.getSort());

        List<ClaimResponse> content = claims
                .stream()
                .map(claimPopulator::claimToClaimResponseConverter)
                .toList();

        return new PagedResponse<>(
                content, idPage.getNumber(), idPage.getSize(),
                idPage.getTotalElements(), idPage.getTotalPages(),
                idPage.isLast()
        );
    }

    @Override
    public boolean isOwner(Long claimId, String username) {

        return claimRepository.findById(claimId)
                .map(claim -> username.equals(claim.getCreatedBy()))
                .orElse(false);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CachePut(value = "claims", key = "#id")
    public ClaimResponse approveClaim(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ClaimNotFoundException(claimId));

        if (claim.getStatus() == ClaimStatus.APPROVED) {
            throw new InvalidClaimException("Claim with ID " + claimId + " is already approved.");
        }

        if (claim.getStatus() == ClaimStatus.REJECTED) {
            throw new InvalidClaimException("Cannot approve a claim that has already been rejected.");
        }

        claim.setStatus(ClaimStatus.APPROVED);

        return claimPopulator.claimToClaimResponseConverter(claim);
    }
}
