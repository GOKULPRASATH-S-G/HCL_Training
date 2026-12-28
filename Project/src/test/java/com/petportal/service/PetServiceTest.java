package com.petportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.dto.PetDtos.PetResponse;
import com.petportal.factory.PetProfileFactory;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.Shelter;
import com.petportal.repository.AdoptionApplicationRepository;
import com.petportal.repository.AppointmentRepository;
import com.petportal.repository.PetRepository;
import com.petportal.repository.ShelterRepository;
import com.petportal.repository.VaccinationRepository;
import com.petportal.repository.VisitRecordRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @Mock
    private ShelterRepository shelterRepository;

    @Mock
    private PetProfileFactory petProfileFactory;

    @Mock
    private AdoptionApplicationRepository adoptionApplicationRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private VisitRecordRepository visitRecordRepository;

    @Mock
    private VaccinationRepository vaccinationRepository;

    @InjectMocks
    private PetService petService;

    private Shelter shelter;

    @BeforeEach
    void setUp() {
        shelter = new Shelter("Blue Cross", "Chennai");
        ReflectionTestUtils.setField(shelter, "id", 1L);
    }

    @Test
    void createUsesFactoryAndReturnsSavedPet() {
        CreatePetRequest request = new CreatePetRequest(
                "  Bruno ", PetSpecies.DOG, "Indie", LocalDate.of(2023, 5, 1),
                1L, List.of("friendly", "CALM"), "https://example.org/bruno.jpg");
        Pet built = new Pet("Bruno", PetSpecies.DOG, "Indie", LocalDate.of(2023, 5, 1),
                "https://example.org/bruno.jpg", Set.of("friendly", "calm"), shelter);
        ReflectionTestUtils.setField(built, "id", 99L);

        when(shelterRepository.findById(1L)).thenReturn(Optional.of(shelter));
        when(petProfileFactory.create(request, shelter)).thenReturn(built);
        when(petRepository.save(built)).thenReturn(built);

        PetResponse response = petService.create(request);

        verify(petProfileFactory).create(request, shelter);
        verify(petRepository).save(built);
        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.name()).isEqualTo("Bruno");
        assertThat(response.shelterId()).isEqualTo(1L);
        assertThat(response.traits()).containsExactly("calm", "friendly");
    }

    @Test
    void getUnknownIdThrowsResourceNotFound() {
        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.get(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
