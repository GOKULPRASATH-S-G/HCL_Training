package com.petportal.dto;

import com.petportal.model.AdoptionCertificate;
import com.petportal.model.ApplicationStatus;
import com.petportal.model.PetSpecies;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class AdoptionDtos {

    private AdoptionDtos() {
    }

    @Schema(description = "Request payload to submit an adoption application")
    public record SubmitApplicationRequest(
            @Schema(description = "Positive identifier of the pet to adopt", example = "1")
            @NotNull @Positive Long petId,
            @Schema(description = "Description of the applicant's home environment and experience",
                    example = "Fenced garden and prior experience caring for adult dogs")
            @NotBlank @Size(max = 1000) String homeDescription) {
    }

    @Schema(description = "Request payload to schedule a pre-adoption home visit")
    public record ScheduleHomeVisitRequest(
            @Schema(description = "Scheduled visit timestamp in ISO-8601 UTC format (must be present or future)",
                    example = "2027-01-05T10:00:00Z")
            @NotNull @FutureOrPresent Instant scheduledAt) {
    }

    /** Deliberately contains no applicant personal data (NFR-P4). */
    @Schema(description = "Adoption application state response without exposing applicant contact details")
    public record ApplicationResponse(
            @Schema(description = "Unique application identifier", example = "1") Long id,
            @Schema(description = "Target pet identifier", example = "1") Long petId,
            @Schema(description = "Current application workflow status", example = "SUBMITTED")
            ApplicationStatus status,
            @Schema(description = "Scheduled home visit timestamps in ISO-8601 UTC format",
                    example = "[\"2027-01-05T10:00:00Z\"]")
            List<Instant> homeVisitTimes,
            @Schema(description = "Submission timestamp in ISO-8601 UTC format", example = "2026-12-20T09:15:00Z")
            Instant createdAt,
            @Schema(description = "Decision timestamp in ISO-8601 UTC format, or null while open",
                    example = "2026-12-22T14:30:00Z")
            Instant decidedAt) {
    }

    @Schema(description = "Issued adoption certificate details for an approved adoption")
    public record CertificateResponse(
            @Schema(description = "Unique certificate number", example = "PAC-1") String certificateNumber,
            @Schema(description = "Adopted pet name", example = "Bruno") String petName,
            @Schema(description = "Adopted pet species", example = "DOG") PetSpecies species,
            @Schema(description = "Approved adopter full name", example = "Asha Raman") String adopterName,
            @Schema(description = "Originating shelter name", example = "Hope Paws Shelter") String shelterName,
            @Schema(description = "Issuance timestamp in ISO-8601 UTC format", example = "2026-12-22T14:30:00Z")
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
