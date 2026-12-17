package com.petportal.factory;

import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.model.Shelter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.petportal.model.Pet;

/** Factory: builds a correctly-initialised Pet (name trimming and trait cleanup). */
@Component
public class PetProfileFactory {

    private static final int MAX_TRAITS = 10;

    public Pet create(CreatePetRequest request, Shelter shelter) {
        return new Pet(
                request.name().trim(),
                request.species(),
                request.breed(),
                request.birthDate(),
                request.photoUrl(),
                normalizeTraits(request.traits()),
                shelter);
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
