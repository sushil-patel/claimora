package com.claimora.app.entity;

import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.enums.ClaimType;
import com.claimora.app.audit.Auditable;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "claims",
        indexes = {
                @Index(name = "idx_claims_deleted_modified", columnList = "deleted, modified_at DESC")
        })
@Getter
@Setter
@SQLDelete(sql = "UPDATE claims SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Claim extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(unique = true)
    private String policyNumber;

    @Column(nullable = false)
    private String claimantName;

    @Column(nullable = false)
    private BigDecimal claimAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType claimType;

    @OneToMany(
            mappedBy = "claim",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    private List<ClaimDocument> documents = new ArrayList<>();

    @Column(nullable = false)
    private ClaimStatus status;

    @Column(length = 1000)
    private String description;

    public void addDocument(ClaimDocument document){
        documents.add(document);
        document.setClaim(this);
    }
}
