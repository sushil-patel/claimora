package com.claimora.app.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ClaimSummary {
    Long getId();

    String getPolicyNumber();

    String getStatus();

    BigDecimal getClaimAmount();

    LocalDateTime getCreatedAt();
}
