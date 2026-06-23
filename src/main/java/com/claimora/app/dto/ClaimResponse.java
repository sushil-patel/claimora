package com.claimora.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClaimResponse {
    private Long claimId;

    @NotBlank
    private String status;
}
