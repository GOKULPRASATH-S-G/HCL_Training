package com.petportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.model.AdoptionApplication;
import com.petportal.model.AppUser;
import com.petportal.model.ApplicationStatus;
import com.petportal.model.Owner;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.PetStatus;
import com.petportal.model.Role;
import com.petportal.model.Shelter;
import com.petportal.repository.AdoptionApplicationRepository;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.security.AuthenticatedUser;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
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
class AdoptionServiceTest {

    @Mock
    private AdoptionApplicationRepository applicationRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private AdoptionService adoptionService;

    private AppUser adopterUser;
    private Owner adopterOwner;
    private AppUser otherAdopterUser;
    private Owner otherOwner;
    private Pet pet;

    @BeforeEach
    void setUp() {
        adopterUser = new AppUser("asha@example.com", "$2a$12$hash", "Asha Raman", "+91 98765 43210", Role.ADOPTER);
        ReflectionTestUtils.setField(adopterUser, "id", 10L);
        adopterOwner = new Owner("Asha Raman", "asha@example.com", "+91 98765 43210", adopterUser);
        ReflectionTestUtils.setField(adopterOwner, "id", 100L);

        otherAdopterUser = new AppUser("ravi@example.com", "$2a$12$hash", "Ravi Kumar", null, Role.ADOPTER);
        ReflectionTestUtils.setField(otherAdopterUser, "id", 20L);
        otherOwner = new Owner("Ravi Kumar", "ravi@example.com", null, otherAdopterUser);
        ReflectionTestUtils.setField(otherOwner, "id", 200L);

        Shelter shelter = new Shelter("Hope Shelter", "Bengaluru");
        ReflectionTestUtils.setField(shelter, "id", 1L);
        pet = new Pet("Bruno", PetSpecies.DOG, "Indie", LocalDate.of(2023, 4, 1), null, Set.of("calm"), shelter);
        ReflectionTestUtils.setField(pet, "id", 5L);
    }

    @Nested
    class SubmitAndAccess {

        @Test
        void submitPersistsSubmittedStatusWithCallersOwner() {
            SubmitApplicationRequest request = new SubmitApplicationRequest(pet.getId(), "Fenced garden");
            when(appUserRepository.findById(10L)).thenReturn(Optional.of(adopterUser));
            when(petRepository.findById(5L)).thenReturn(Optional.of(pet));
            when(ownerRepository.findByUserId(10L)).thenReturn(Optional.of(adopterOwner));
            when(applicationRepository.save(any(AdoptionApplication.class)))
                    .thenAnswer(inv -> {
                        AdoptionApplication app = inv.getArgument(0);
                        ReflectionTestUtils.setField(app, "id", 50L);
                        return app;
                    });

            ApplicationResponse response = adoptionService.submit(10L, request);

            ArgumentCaptor<AdoptionApplication> captor = ArgumentCaptor.forClass(AdoptionApplication.class);
            verify(applicationRepository).save(captor.capture());
            AdoptionApplication saved = captor.getValue();
            assertThat(saved.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
            assertThat(saved.getApplicant()).isSameAs(adopterOwner);
            assertThat(response.id()).isEqualTo(50L);
            assertThat(response.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        }

        @Test
        void getAnotherAdoptersApplicationThrowsOwnershipViolation() {
            AdoptionApplication application = new AdoptionApplication(pet, adopterOwner, "Apartment");
            ReflectionTestUtils.setField(application, "id", 77L);
            when(applicationRepository.findById(77L)).thenReturn(Optional.of(application));

            AuthenticatedUser otherCaller = new AuthenticatedUser(20L, Role.ADOPTER);

            assertThatThrownBy(() -> adoptionService.get(77L, otherCaller))
                    .isInstanceOf(OwnershipViolationException.class);
        }
    }

    @Nested
    class WorkflowTransitions {

        @Test
        void approveMarksPetAdoptedAndRejectsEveryOtherOpenApplication() {
            AdoptionApplication winning = new AdoptionApplication(pet, adopterOwner, "House with yard");
            ReflectionTestUtils.setField(winning, "id", 1L);
            winning.startReview();
            winning.scheduleHomeVisit(Instant.now().plus(2, ChronoUnit.DAYS));

            AdoptionApplication competingOne = new AdoptionApplication(pet, otherOwner, "Villa");
            ReflectionTestUtils.setField(competingOne, "id", 2L);
            AdoptionApplication competingTwo = new AdoptionApplication(pet, otherOwner, "Condo");
            ReflectionTestUtils.setField(competingTwo, "id", 3L);
            competingTwo.startReview();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(winning));
            when(applicationRepository.findByPetIdAndStatusIn(5L, Set.of(
                    ApplicationStatus.SUBMITTED,
                    ApplicationStatus.UNDER_REVIEW,
                    ApplicationStatus.HOME_VISIT_SCHEDULED)))
                    .thenReturn(List.of(competingOne, competingTwo));

            ApplicationResponse result = adoptionService.approve(1L);

            assertThat(result.status()).isEqualTo(ApplicationStatus.APPROVED);
            assertThat(pet.getStatus()).isEqualTo(PetStatus.ADOPTED);
            assertThat(pet.getOwner()).isSameAs(adopterOwner);
            assertThat(competingOne.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
            assertThat(competingTwo.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        }

        @Test
        void approveWhenPetIsAlreadyAdoptedThrowsAndLeavesOtherApplicationsUnchanged() {
            AdoptionApplication target = new AdoptionApplication(pet, adopterOwner, "House with yard");
            ReflectionTestUtils.setField(target, "id", 1L);
            target.startReview();
            target.scheduleHomeVisit(Instant.now().plus(2, ChronoUnit.DAYS));

            AdoptionApplication competing = new AdoptionApplication(pet, otherOwner, "Villa");
            ReflectionTestUtils.setField(competing, "id", 2L);

            pet.markAdopted(otherOwner);
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(target));

            assertThatThrownBy(() -> adoptionService.approve(1L))
                    .isInstanceOf(BusinessRuleViolationException.class);

            assertThat(competing.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
            verify(applicationRepository, never()).findByPetIdAndStatusIn(any(), any());
        }

        @Test
        void rejectAnApprovedApplicationThrowsBusinessRuleViolation() {
            AdoptionApplication approved = new AdoptionApplication(pet, adopterOwner, "House with yard");
            ReflectionTestUtils.setField(approved, "id", 1L);
            approved.startReview();
            approved.scheduleHomeVisit(Instant.now().plus(2, ChronoUnit.DAYS));
            approved.approve();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(approved));

            assertThatThrownBy(() -> adoptionService.reject(1L))
                    .isInstanceOf(BusinessRuleViolationException.class);
        }
    }
}
