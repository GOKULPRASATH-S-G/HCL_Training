package com.petportal.dto;

import com.petportal.model.PetSpecies;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public final class PetDtos {

    private PetDtos() {
    }

    @Schema(description = "Request payload to create a pet listing")
    public record CreatePetRequest(
            @Schema(description = "Pet name", example = "Bruno") @NotBlank @Size(max = 120) String name,
            @Schema(description = "Pet species", example = "DOG") @NotNull PetSpecies species,
            @Schema(description = "Optional breed description", example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(description = "Pet birth date in yyyy-MM-dd format (cannot be in the future)", example = "2023-03-01")
            @NotNull @PastOrPresent LocalDate birthDate,
            @Schema(description = "Positive identifier of the shelter hosting the pet", example = "1")
            @NotNull @Positive Long shelterId,
            @Schema(description = "Up to 10 normalized behavioral traits", example = "[\"friendly\", \"energetic\"]")
            @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(description = "Optional URL to a pet photo", example = "https://example.org/pets/bruno.jpg")
            @Size(max = 500) String photoUrl) {
    }

    @Schema(description = "Full replacement payload for editable pet listing fields")
    public record UpdatePetRequest(
            @Schema(description = "Pet name", example = "Bruno") @NotBlank @Size(max = 120) String name,
            @Schema(description = "Optional breed description", example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(description = "Pet birth date in yyyy-MM-dd format (cannot be in the future)", example = "2023-03-01")
            @NotNull @PastOrPresent LocalDate birthDate,
            @Schema(description = "Up to 10 normalized behavioral traits", example = "[\"friendly\", \"energetic\"]")
            @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(description = "Optional URL to a pet photo", example = "https://example.org/pets/bruno.jpg")
            @Size(max = 500) String photoUrl) {
    }

    @Schema(description = "Partial update payload; null fields are left unchanged")
    public record PatchPetRequest(
            @Schema(description = "Updated pet name (when provided, must not be blank)", example = "Bruno")
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 120) String name,
            @Schema(description = "Updated breed description", example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(description = "Updated birth date in yyyy-MM-dd format (cannot be in the future)", example = "2023-03-01")
            @PastOrPresent LocalDate birthDate,
            @Schema(description = "Replacement trait list (up to 10 items)", example = "[\"friendly\", \"energetic\"]")
            @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(description = "Updated photo URL", example = "https://example.org/pets/bruno.jpg")
            @Size(max = 500) String photoUrl) {
    }

    @Schema(description = "Public pet listing response")
    public record PetResponse(
            @Schema(description = "Unique pet identifier", example = "1") Long id,
            @Schema(description = "Pet name", example = "Bruno") String name,
            @Schema(description = "Pet species", example = "DOG") PetSpecies species,
            @Schema(description = "Breed description", example = "Labrador mix") String breed,
            @Schema(description = "Pet birth date in yyyy-MM-dd format", example = "2023-03-01") LocalDate birthDate,
            @Schema(description = "Adoption lifecycle status (AVAILABLE, RESERVED, or ADOPTED)", example = "AVAILABLE")
            String status,
            @Schema(description = "Hosting shelter identifier", example = "1") Long shelterId,
            @Schema(description = "Photo URL", example = "https://example.org/pets/bruno.jpg") String photoUrl,
            @Schema(description = "Sorted lowercase trait tags", example = "[\"calm\", \"friendly\"]") Set<String> traits) {
    }
}
