package com.claimora.app.enums;

public enum ClaimStatus {
    SUBMITTED(10),
    UNDER_REVIEW(20),
    APPROVED(30),
    REJECTED(40);

    private final int id;
    ClaimStatus(int id) { this.id = id; }
    public int getId() { return id; }

    public static ClaimStatus fromId(int id) {
        for (ClaimStatus status : values()) {
            if (status.getId() == id) return status;
        }
        throw new IllegalArgumentException("Unknown id: " + id);
    }
}
