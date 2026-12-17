package com.petportal.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Stores the sealed PetStatus as its text code. */
@Converter
public class PetStatusConverter implements AttributeConverter<PetStatus, String> {

    @Override
    public String convertToDatabaseColumn(PetStatus attribute) {
        return attribute == null ? null : attribute.code();
    }

    @Override
    public PetStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : PetStatus.fromCode(dbData);
    }
}
