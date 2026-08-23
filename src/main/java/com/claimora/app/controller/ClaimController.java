package com.claimora.app.controller;

import com.claimora.app.dto.*;
import com.claimora.app.projection.ClaimSummary;
import com.claimora.app.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("${app.v1.endpoint}")
public class ClaimController {
    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Value("${spring.application.name:defaultApp}")
    private String appName;

    @Value("${info.app.version}")
    private String appVersion;

    @GetMapping("/health")
    public String getAppName() {
        return "Current running " + appName + " of version - " + appVersion;
    }

    @PostMapping("/claims")
//    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ClaimResponse> submit(
            @Valid @RequestBody ClaimRequest request
            ) {

        ClaimResponse response = claimService.submitClaim(request);
        return ResponseEntity
                .created(URI.create("/claims/" + response.getClaimId()))
                .body(response);
    }

    @PostMapping("/claims/{claimId}/documents")
    public ResponseEntity<List<ClaimDocumentResponse>> submitDocuments(
            @RequestBody List<@Valid ClaimDocumentRequest> requests,
            @PathVariable Long claimId
            ) {
        List<ClaimDocumentResponse> responses = claimService.submitClaimDocuments(requests, claimId);
        return ResponseEntity
                .status(HttpStatus.CREATED.value())
                .body(responses);
    }

    @GetMapping("/claims/{id:\\d+}")
    @PreAuthorize(
            "hasRole('ADMIN') or @claimService.isOwner(#id, authentication.name)"
    )
    public ResponseEntity<ClaimResponse> getClaimById(
            @Valid @PathVariable Long id
    ) {

        ClaimResponse response = claimService.getClaimById(id);
        return ResponseEntity.ok(response);
    }

    // Usage: http://localhost:8081/api/v1/claims/claimNo?claimNo=5
    @GetMapping("/claims/claimNo")
    public String getClaimsWithClaimNo(
            @RequestParam String claimNo) {
        return "Claim with id - " + claimNo + " is APPROVED";
    }

    // Usage: http://localhost:8081/api/v1/claims/status?status=APPROVED
    @GetMapping("/claims/status")
    public String getClaimsWithStatus(
            @RequestParam String status) {
        return "Searching claims by status " + status;
    }

    @GetMapping("/claims")
    @PreAuthorize("hasRole('ADMIN')")
    public PagedResponse<ClaimResponse> getClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "modifiedAt") String sortBy
    ) {
        return claimService.getClaims(page, size, sortBy);
    }

    @GetMapping("/summary")
    public List<ClaimSummary> getSummary() {
        return claimService.findAllProjectedBy();
    }

    @DeleteMapping("/claims/{id}")
    public ResponseEntity<ClaimResponse> deleteClaim(@PathVariable Long id) {

        ClaimResponse response = claimService.deleteClaimById(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT.value())
                .body(response);
    }

    @PatchMapping("/claims/{id:\\d+}/approve")
    public ResponseEntity<ClaimResponse> approveClaim(
            @PathVariable Long id
    ) {
        ClaimResponse response = claimService.approveClaim(id);
        return ResponseEntity.ok(response);
    }
}
