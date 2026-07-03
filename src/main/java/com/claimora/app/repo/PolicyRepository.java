package com.claimora.app.repo;

import com.claimora.app.entity.Policy;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    Policy findByPolicyNumber(String policyNumber);
}
