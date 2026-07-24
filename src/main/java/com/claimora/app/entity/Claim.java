package com.claimora.app.entity;

import com.claimora.app.enums.ClaimStatus;
import com.claimora.app.enums.ClaimType;
import com.claimora.app.helper.Auditable;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "claims")
@Getter
@Setter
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
