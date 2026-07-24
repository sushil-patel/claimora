package com.claimora.app.populator;

import com.claimora.app.dto.ClaimDocumentRequest;
import com.claimora.app.dto.ClaimDocumentResponse;
import com.claimora.app.dto.ClaimRequest;
import com.claimora.app.dto.ClaimResponse;
import com.claimora.app.entity.Claim;
import com.claimora.app.entity.ClaimDocument;
import com.claimora.app.enums.ClaimStatus;

import java.util.ArrayList;
import java.util.List;

public class ClaimDocumentPopulator {
    private ClaimDocumentPopulator() {
        /* This utility class should not be instantiated */
    }

    public static List<ClaimDocument> claimDocumentRequestToClaimDocumentConverter(
            List<ClaimDocumentRequest> requests, Claim claim) {
        List<ClaimDocument> claimDocuments = new ArrayList<>();
        for (ClaimDocumentRequest request : requests) {
            claimDocuments.add(
                    new ClaimDocument(
                            claim, request.getDocumentType(), request.getDocumentUrl()));
        }
        return claimDocuments;
    }

    public static List<ClaimDocumentResponse> claimDocumentToClaimDocumentResponseConverter(
            List<ClaimDocument> claimDocuments) {
        List<ClaimDocumentResponse> claimDocumentsResponse = new ArrayList<>();
        for (ClaimDocument claimDocument : claimDocuments) {
            claimDocumentsResponse.add(new ClaimDocumentResponse(
                    claimDocument.getId(), claimDocument.getDocumentType(), claimDocument.getModifiedAt()));
        }
        return claimDocumentsResponse;
    }
}
