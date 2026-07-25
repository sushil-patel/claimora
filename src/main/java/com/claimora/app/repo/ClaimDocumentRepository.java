package com.claimora.app.repo;

import com.claimora.app.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {
    @Modifying
    @Query("UPDATE ClaimDocument d SET d.deleted = true, d.modifiedAt = CURRENT_TIMESTAMP WHERE d.claim.id = :claimId AND d.deleted = false")
    void softDeleteByClaimId(@Param("claimId") Long id);
}
