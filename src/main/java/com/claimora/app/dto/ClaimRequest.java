package com.claimora.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClaimRequest {
    @NotBlank
    private String claimNo;

    @Min(1)
    private Double amount;

    @NotBlank
    private String claimantName;

    @NotBlank
    private String policyNo;
}
