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
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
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
}
