package com.petportal.pet.dto;

import com.petportal.pet.PetSpecies;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public final class PetDtos {

    private PetDtos() {
    }

    public record CreatePetRequest(
            @Schema(example = "Bruno") @NotBlank @Size(max = 120) String name,
            @Schema(example = "DOG") @NotNull PetSpecies species,
            @Schema(example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(example = "2023-03-01") @NotNull @PastOrPresent LocalDate birthDate,
            @Schema(example = "1") @NotNull Long shelterId,
            @Schema(example = "150.00") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal adoptionFee,
            @Schema(example = "[\"friendly\", \"energetic\"]") @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(example = "https://example.org/pets/bruno.jpg") @Size(max = 500) String photoUrl) {
    }

    public record UpdatePetRequest(
            @Schema(example = "Bruno") @NotBlank @Size(max = 120) String name,
            @Schema(example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(example = "2023-03-01") @NotNull @PastOrPresent LocalDate birthDate,
            @Schema(example = "150.00") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal adoptionFee,
            @Schema(example = "[\"friendly\", \"energetic\"]") @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(example = "https://example.org/pets/bruno.jpg") @Size(max = 500) String photoUrl) {
    }

    public record PatchPetRequest(
            @Schema(example = "Bruno")
            @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
            @Size(max = 120) String name,
            @Schema(example = "Labrador mix") @Size(max = 80) String breed,
            @Schema(example = "2023-03-01") @PastOrPresent LocalDate birthDate,
            @Schema(example = "150.00") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal adoptionFee,
            @Schema(example = "[\"friendly\", \"energetic\"]") @Size(max = 10) List<@Size(max = 40) String> traits,
            @Schema(example = "https://example.org/pets/bruno.jpg") @Size(max = 500) String photoUrl) {
    }

    public record PetResponse(
            Long id,
            String name,
            PetSpecies species,
            String breed,
            LocalDate birthDate,
            BigDecimal adoptionFee,
            String status,
            Long shelterId,
            String photoUrl,
            Set<String> traits) {
    }
}
