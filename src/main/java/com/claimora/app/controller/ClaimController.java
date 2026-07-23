package com.claimora.app.controller;

import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.dto.PagedResponse;
import com.claimora.app.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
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
    public ResponseEntity<ClaimResponse> submit(
            @Valid @RequestBody ClaimRequest request
            ) {

        ClaimResponse response = claimService.submitClaim(request);
        return ResponseEntity
                .created(URI.create("/claims/" + response.getClaimId()))
                .body(response);
    }

    @GetMapping("/claims/{id}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @Valid @PathVariable Long id
    ) {

        ClaimResponse response = claimService.getClaimById(id);
        return ResponseEntity
                .created(URI.create("/claims/" + response.getClaimId()))
                .body(response);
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
    public PagedResponse<ClaimResponse> getClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "modifiedAt") String sortBy
    ) {
        return claimService.getClaims(page, size, sortBy);
    }
}
