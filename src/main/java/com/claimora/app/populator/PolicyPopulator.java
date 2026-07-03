package com.claimora.app.populator;

import com.claimora.app.entity.Claim;
import com.claimora.app.entity.Policy;

public class PolicyPopulator {
    private PolicyPopulator() {
        /* This utility class should not be instantiated */
    }

    public static Policy claimToPolicy(Claim claim) {
        Policy policy = new Policy();
        policy.setPolicyNumber(claim.getPolicyNumber());
        policy.setTotalClaims(0);
        return policy;
    }
}
