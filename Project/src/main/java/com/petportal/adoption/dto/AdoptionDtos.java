package com.petportal.adoption.dto;

import com.petportal.adoption.AdoptionCertificate;
import com.petportal.adoption.ApplicationStatus;
import com.petportal.pet.PetSpecies;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class AdoptionDtos {

    private AdoptionDtos() {
    }

    public record SubmitApplicationRequest(
            @Schema(example = "1") @NotNull Long petId,
            @Schema(example = "Asha Raman") @NotBlank @Size(max = 120) String applicantName,
            @Schema(example = "asha@example.com") @NotBlank @Email @Size(max = 160) String applicantEmail,
            @Schema(example = "+91 98765 43210") @Pattern(regexp = "^[+0-9 ()-]{7,30}$") String applicantPhone,
            @Schema(example = "Fenced yard and family at home") @NotBlank @Size(max = 1000) String homeDescription) {
    }

    public record ScheduleHomeVisitRequest(
            @Schema(example = "2027-01-05T10:00:00Z") @NotNull @FutureOrPresent Instant scheduledAt) {
    }

    /** Deliberately contains no applicant personal data (NFR-P4). */
    public record ApplicationResponse(
            Long id,
            Long petId,
            ApplicationStatus status,
            List<Instant> homeVisitTimes,
            Instant createdAt,
            Instant decidedAt) {
    }

    public record CertificateResponse(
            String certificateNumber,
            String petName,
            PetSpecies species,
            String adopterName,
            String shelterName,
            Instant issuedAt) {

        public static CertificateResponse from(AdoptionCertificate certificate) {
            return new CertificateResponse(
                    certificate.getCertificateNumber(),
                    certificate.getPetName(),
                    certificate.getSpecies(),
                    certificate.getAdopterName(),
                    certificate.getShelterName(),
                    certificate.getIssuedAt());
        }
    }
}
