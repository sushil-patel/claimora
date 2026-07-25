package com.claimora.app.entity;

import com.claimora.app.enums.DocumentType;
import com.claimora.app.audit.Auditable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
        name = "claim_documents",
        indexes = {
                @Index(name = "idx_claim_docs_claim_deleted", columnList = "claim_id, deleted")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SQLDelete(sql = "UPDATE claim_documents SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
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