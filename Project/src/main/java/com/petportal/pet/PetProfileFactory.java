package com.petportal.pet;

import com.petportal.pet.dto.PetDtos.CreatePetRequest;
import com.petportal.shelter.Shelter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Factory: builds a correctly-initialised Pet for each species (species defaults, trait cleanup). */
@Component
public class PetProfileFactory {

    private static final BigDecimal DOG_DEFAULT_FEE = new BigDecimal("150.00");
    private static final BigDecimal CAT_DEFAULT_FEE = new BigDecimal("75.00");
    private static final int MAX_TRAITS = 10;
    private static final int FEE_SCALE = 2;

    public Pet create(CreatePetRequest request, Shelter shelter) {
        BigDecimal fee = resolveAdoptionFee(request.adoptionFee(), request.species());
        return new Pet(
                request.name().trim(),
                request.species(),
                request.breed(),
                request.birthDate(),
                fee,
                request.photoUrl(),
                normalizeTraits(request.traits()),
                shelter);
    }

    public BigDecimal resolveAdoptionFee(BigDecimal requestedFee, PetSpecies species) {
        return requestedFee != null ? scaleFee(requestedFee) : defaultFeeFor(species);
    }

    public BigDecimal scaleFee(BigDecimal fee) {
        return fee.setScale(FEE_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal defaultFeeFor(PetSpecies species) {
        return switch (species) {
            case DOG -> DOG_DEFAULT_FEE;
            case CAT -> CAT_DEFAULT_FEE;
        };
    }

    public Set<String> normalizeTraits(List<String> raw) {
        if (raw == null) {
            return Set.of();
        }
        return raw.stream()
                .filter(Objects::nonNull)
                .map(trait -> trait.trim().toLowerCase(Locale.ROOT))
                .filter(trait -> !trait.isBlank())
                .distinct()
                .limit(MAX_TRAITS)
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}
