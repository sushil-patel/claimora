package com.claimora.app.entity;

import com.claimora.app.enums.DocumentType;
import com.claimora.app.helper.Auditable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "claim_documents")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClaimDocument extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @NotNull
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private String documentUrl;

    public ClaimDocument(Claim claim, DocumentType documentType, String documentUrl) {
        this.claim = claim;
        this.documentType = documentType;
        this.documentUrl = documentUrl;
    }
}