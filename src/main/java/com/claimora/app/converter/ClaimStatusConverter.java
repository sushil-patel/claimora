package com.claimora.app.converter;

import com.claimora.app.enums.ClaimStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ClaimStatusConverter implements AttributeConverter<ClaimStatus, Integer> {


    @Override
    public Integer convertToDatabaseColumn(ClaimStatus status) {
        return status != null ? status.getId() : null;
    }

    @Override
    public ClaimStatus convertToEntityAttribute(Integer dbData) {
        return dbData != null ? ClaimStatus.fromId(dbData) : null;
    }
}
