package com.claimora.app.repo;

import com.claimora.app.entity.Claim;
import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.enums.ClaimType;
import com.claimora.app.projection.ClaimSummary;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    @EntityGraph(attributePaths = {"documents"})
    Optional<Claim> findById(Long id);

    List<Claim> findByPolicyNumber(String policyNumber);

    List<Claim> findByStatusAndClaimType(ClaimStatus status, ClaimType type);

    Page<Claim> findByStatus(ClaimStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "documents")
    @NonNull
    Page<Claim> findAll(@NonNull Pageable pageable);

    List<ClaimSummary> findAllProjectedBy();

    @Query("SELECT c.id FROM Claim c")
    Page<Long> findClaimIds(Pageable pageable);

    @Query("SELECT DISTINCT c FROM Claim c LEFT JOIN FETCH c.documents WHERE c.id IN :ids")
    List<Claim> findAllWithDocumentsByIds(@Param("ids") List<Long> ids, Sort sort);

    @Modifying
    @Query("UPDATE Claim c SET c.deleted = true, c.modifiedAt = CURRENT_TIMESTAMP WHERE c.id = :claimId AND c.deleted = false")
    void softDeleteById(@Param("claimId") Long id);
}
