package com.petportal.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.InvalidRequestException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PetLifecycleTest {

    private final Shelter shelter = new Shelter("Hope Paws Shelter", "Bengaluru");

    private Pet newPet() {
        return new Pet("Bruno", PetSpecies.DOG, "Mixed", LocalDate.of(2023, 3, 1),
                null, Set.of("friendly"), shelter);
    }

    @Test
    void newPetIsAvailableAndOpenForAdoption() {
        Pet pet = newPet();

        assertThat(pet.getStatus()).isEqualTo(PetStatus.AVAILABLE);
        assertThat(pet.isOpenForAdoption()).isTrue();
    }

    @Test
    void adoptedPetCannotBeReservedOrAdoptedAgain() {
        Pet pet = newPet();
        pet.markAdopted(new Owner("Asha", "asha@example.com", null));

        assertThat(pet.getStatus()).isEqualTo(PetStatus.ADOPTED);
        assertThat(pet.isOpenForAdoption()).isFalse();
        assertThatThrownBy(pet::reserve).isInstanceOf(BusinessRuleViolationException.class);
        assertThatThrownBy(() -> pet.markAdopted(new Owner("Ravi", "ravi@example.com", null)))
                .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void statusCodesRoundTrip() {
        for (PetStatus status : List.of(PetStatus.AVAILABLE, PetStatus.RESERVED, PetStatus.ADOPTED)) {
            assertThat(PetStatus.fromCode(status.code())).isEqualTo(status);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOST", "PENDING", "available", ""})
    void unknownStatusCodesAreRejectedWithInvalidRequest(String code) {
        assertThatThrownBy(() -> PetStatus.fromCode(code))
                .isInstanceOf(InvalidRequestException.class);
    }
}
