package com.petportal.adoption;

import com.petportal.pet.PetSpecies;
import java.time.Instant;

/** Immutable adoption certificate. Built with the Builder so every required field is checked in one place. */
public final class AdoptionCertificate {

    private final String certificateNumber;
    private final String petName;
    private final PetSpecies species;
    private final String adopterName;
    private final String shelterName;
    private final Instant issuedAt;

    private AdoptionCertificate(Builder builder) {
        this.certificateNumber = builder.certificateNumber;
        this.petName = builder.petName;
        this.species = builder.species;
        this.adopterName = builder.adopterName;
        this.shelterName = builder.shelterName;
        this.issuedAt = builder.issuedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCertificateNumber() { return certificateNumber; }
    public String getPetName() { return petName; }
    public PetSpecies getSpecies() { return species; }
    public String getAdopterName() { return adopterName; }
    public String getShelterName() { return shelterName; }
    public Instant getIssuedAt() { return issuedAt; }

    public static final class Builder {

        private String certificateNumber;
        private String petName;
        private PetSpecies species;
        private String adopterName;
        private String shelterName;
        private Instant issuedAt;

        private Builder() {
        }

        public Builder certificateNumber(String value) {
            this.certificateNumber = value;
            return this;
        }

        public Builder petName(String value) {
            this.petName = value;
            return this;
        }

        public Builder species(PetSpecies value) {
            this.species = value;
            return this;
        }

        public Builder adopterName(String value) {
            this.adopterName = value;
            return this;
        }

        public Builder shelterName(String value) {
            this.shelterName = value;
            return this;
        }

        public Builder issuedAt(Instant value) {
            this.issuedAt = value;
            return this;
        }

        public AdoptionCertificate build() {
            require(certificateNumber, "certificateNumber");
            require(petName, "petName");
            require(species, "species");
            require(adopterName, "adopterName");
            require(shelterName, "shelterName");
            require(issuedAt, "issuedAt");
            return new AdoptionCertificate(this);
        }

        private static void require(Object value, String field) {
            if (value == null) {
                throw new IllegalStateException("Certificate field is required: " + field);
            }
        }
    }
}
