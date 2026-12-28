package com.petportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.dto.ClinicDtos.AppointmentResponse;
import com.petportal.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.model.AppUser;
import com.petportal.model.Appointment;
import com.petportal.model.Owner;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.model.Vet;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.AppointmentRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.repository.VetRepository;
import com.petportal.repository.VisitRecordRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ClinicServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private VisitRecordRepository visitRecordRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private VetRepository vetRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private ClinicService clinicService;

    private AppUser caller;
    private Owner callerOwner;
    private Owner otherOwner;
    private Pet ownedPet;
    private Pet otherPet;
    private Vet vet;
    private Instant slot;

    @BeforeEach
    void setUp() {
        caller = new AppUser("asha@example.com", "$2a$12$hash", "Asha Raman", null, Role.ADOPTER);
        ReflectionTestUtils.setField(caller, "id", 1L);
        callerOwner = new Owner("Asha Raman", "asha@example.com", null, caller);
        ReflectionTestUtils.setField(callerOwner, "id", 10L);

        AppUser otherUser = new AppUser("other@example.com", "$2a$12$hash", "Other Owner", null, Role.ADOPTER);
        ReflectionTestUtils.setField(otherUser, "id", 2L);
        otherOwner = new Owner("Other Owner", "other@example.com", null, otherUser);
        ReflectionTestUtils.setField(otherOwner, "id", 20L);

        Shelter shelter = new Shelter("Clinic Shelter", "Chennai");
        ReflectionTestUtils.setField(shelter, "id", 100L);

        ownedPet = new Pet("Milo", PetSpecies.DOG, "Beagle", LocalDate.of(2022, 2, 1), null, Set.of("calm"), shelter);
        ReflectionTestUtils.setField(ownedPet, "id", 50L);
        ownedPet.markAdopted(callerOwner);

        otherPet = new Pet("Oscar", PetSpecies.CAT, "DSH", LocalDate.of(2022, 6, 1), null, Set.of("shy"), shelter);
        ReflectionTestUtils.setField(otherPet, "id", 60L);
        otherPet.markAdopted(otherOwner);

        vet = new Vet("Dr. Nair", "LIC-101");
        ReflectionTestUtils.setField(vet, "id", 7L);
        slot = Instant.now().plus(4, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
    }

    @Nested
    class AppointmentBooking {

        @Test
        void bookForOwnedPetSavesOnceWithPetOwnerAndVet() {
            BookAppointmentRequest request = new BookAppointmentRequest(ownedPet.getId(), vet.getId(), slot, "Checkup");
            when(appUserRepository.findById(1L)).thenReturn(Optional.of(caller));
            when(petRepository.findById(50L)).thenReturn(Optional.of(ownedPet));
            when(ownerRepository.findByUserId(1L)).thenReturn(Optional.of(callerOwner));
            when(vetRepository.findById(7L)).thenReturn(Optional.of(vet));
            when(appointmentRepository.existsByVetIdAndScheduledAt(7L, slot)).thenReturn(false);
            when(appointmentRepository.save(any(Appointment.class)))
                    .thenAnswer(inv -> {
                        Appointment saved = inv.getArgument(0);
                        ReflectionTestUtils.setField(saved, "id", 900L);
                        return saved;
                    });

            AppointmentResponse response = clinicService.book(1L, request);

            ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
            verify(appointmentRepository).save(captor.capture());
            Appointment saved = captor.getValue();
            assertThat(saved.getPet()).isSameAs(ownedPet);
            assertThat(saved.getOwner()).isSameAs(callerOwner);
            assertThat(saved.getVet()).isSameAs(vet);
            assertThat(response.id()).isEqualTo(900L);
        }

        @Test
        void bookForPetOwnedBySomeoneElseThrowsOwnershipViolationAndNeverSaves() {
            BookAppointmentRequest request = new BookAppointmentRequest(otherPet.getId(), vet.getId(), slot, "Checkup");
            when(appUserRepository.findById(1L)).thenReturn(Optional.of(caller));
            when(petRepository.findById(60L)).thenReturn(Optional.of(otherPet));
            when(ownerRepository.findByUserId(1L)).thenReturn(Optional.of(callerOwner));

            assertThatThrownBy(() -> clinicService.book(1L, request))
                    .isInstanceOf(OwnershipViolationException.class);

            verify(appointmentRepository, never()).save(any());
        }

        @Test
        void bookAtTakenSlotThrowsBusinessRuleViolationAndNeverSaves() {
            BookAppointmentRequest request = new BookAppointmentRequest(ownedPet.getId(), vet.getId(), slot, "Checkup");
            when(appUserRepository.findById(1L)).thenReturn(Optional.of(caller));
            when(petRepository.findById(50L)).thenReturn(Optional.of(ownedPet));
            when(ownerRepository.findByUserId(1L)).thenReturn(Optional.of(callerOwner));
            when(vetRepository.findById(7L)).thenReturn(Optional.of(vet));
            when(appointmentRepository.existsByVetIdAndScheduledAt(7L, slot)).thenReturn(true);

            assertThatThrownBy(() -> clinicService.book(1L, request))
                    .isInstanceOf(BusinessRuleViolationException.class);

            verify(appointmentRepository, never()).save(any());
        }
    }
}
