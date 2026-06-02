package com.claimora.app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Claim {
    @Id
    private Long id;

    private String claimNumber;

    private Double amount;

    public Claim(Long id, String claimNumber, Double amount) {
        this.id = id;
        this.claimNumber = claimNumber;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}
