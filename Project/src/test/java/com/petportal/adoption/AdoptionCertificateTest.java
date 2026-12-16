package com.petportal.adoption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.petportal.pet.PetSpecies;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class AdoptionCertificateTest {

    @Test
    void builderCreatesCertificateWithAllFields() {
        AdoptionCertificate certificate = AdoptionCertificate.builder()
                .certificateNumber("PAC-1")
                .petName("Bruno")
                .species(PetSpecies.DOG)
                .adopterName("Asha")
                .shelterName("Hope Paws Shelter")
                .issuedAt(Instant.parse("2026-12-10T10:00:00Z"))
                .build();

        assertThat(certificate.getCertificateNumber()).isEqualTo("PAC-1");
        assertThat(certificate.getSpecies()).isEqualTo(PetSpecies.DOG);
    }

    @Test
    void builderRejectsMissingFields() {
        assertThatThrownBy(() -> AdoptionCertificate.builder().petName("Bruno").build())
                .isInstanceOf(IllegalStateException.class);
    }
}
