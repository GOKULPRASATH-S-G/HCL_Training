package com.petportal.service;

import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.model.Owner;
import com.petportal.repository.OwnerRepository;
import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.common.web.CurrentUserProvider;
import com.petportal.model.Role;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.model.AdoptionApplication;
import com.petportal.model.AdoptionCertificate;
import com.petportal.model.ApplicationStatus;
import com.petportal.model.HomeVisit;
import com.petportal.repository.AdoptionApplicationRepository;

/** FR2-FR4: applications, review, home visits and approval. Logs contain IDs only, never personal data. */
@Service
public class AdoptionService {

    private static final Logger log = LoggerFactory.getLogger(AdoptionService.class);
    private static final Set<ApplicationStatus> OPEN_STATUSES = EnumSet.of(
            ApplicationStatus.SUBMITTED,
            ApplicationStatus.UNDER_REVIEW,
            ApplicationStatus.HOME_VISIT_SCHEDULED);

    private final AdoptionApplicationRepository applicationRepository;
    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final CurrentUserProvider currentUserProvider;

    public AdoptionService(AdoptionApplicationRepository applicationRepository, PetRepository petRepository,
            OwnerRepository ownerRepository, CurrentUserProvider currentUserProvider) {
        this.applicationRepository = applicationRepository;
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public ApplicationResponse submit(SubmitApplicationRequest request) {
        currentUserProvider.currentUser()
                .filter(user -> user.getRole() == Role.ADOPTER)
                .ifPresent(adopter -> {
                    if (!request.applicantEmail().trim().equalsIgnoreCase(adopter.getEmail())) {
                        throw new OwnershipViolationException(
                                "Adopters may only submit applications using their own email address.");
                    }
                });
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.petId()));
        if (!pet.isOpenForAdoption()) {
            throw new BusinessRuleViolationException("Pet " + pet.getId() + " is not open for adoption");
        }
        Owner applicant = ownerRepository.findByEmailIgnoreCase(request.applicantEmail())
                .orElseGet(() -> ownerRepository.save(
                        new Owner(request.applicantName(), request.applicantEmail(), request.applicantPhone())));
        AdoptionApplication application = applicationRepository.save(
                new AdoptionApplication(pet, applicant, request.homeDescription()));
        log.info("Application {} submitted for pet {}", application.getId(), pet.getId());
        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> list(ApplicationStatus status, Pageable pageable) {
        Page<AdoptionApplication> page = (status == null)
                ? applicationRepository.findAll(pageable)
                : applicationRepository.findByStatus(status, pageable);
        return page.map(this::toResponse);
    }

    @Transactional
    public ApplicationResponse startReview(Long applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        application.startReview();
        return toResponse(application);
    }

    /** FR3: schedule a home visit. The pet is reserved while the visit is pending. */
    @Transactional
    public ApplicationResponse scheduleHomeVisit(Long applicationId, Instant scheduledAt) {
        AdoptionApplication application = findApplication(applicationId);
        application.scheduleHomeVisit(scheduledAt);
        application.getPet().reserve();
        log.info("Home visit scheduled for application {}", applicationId);
        return toResponse(application);
    }

    /** FR4: approve the adoption, mark the pet adopted and auto-reject competing applications. */
    @Transactional
    public ApplicationResponse approve(Long applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        application.approve();
        Pet pet = application.getPet();
        pet.markAdopted(application.getApplicant());
        rejectOtherOpenApplications(pet.getId());
        log.info("Application {} approved for pet {}", applicationId, pet.getId());
        return toResponse(application);
    }

    @Transactional
    public ApplicationResponse reject(Long applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        application.reject();
        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public AdoptionCertificate certificate(Long applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        if (!application.isApproved()) {
            throw new BusinessRuleViolationException("A certificate is only issued for approved adoptions");
        }
        Pet pet = application.getPet();
        return AdoptionCertificate.builder()
                .certificateNumber("PAC-" + application.getId())
                .petName(pet.getName())
                .species(pet.getSpecies())
                .adopterName(application.getApplicant().getFullName())
                .shelterName(pet.getShelter().getName())
                .issuedAt(application.getDecidedAt())
                .build();
    }

    private void rejectOtherOpenApplications(Long petId) {
        List<AdoptionApplication> open = applicationRepository.findByPetIdAndStatusIn(petId, OPEN_STATUSES);
        open.forEach(AdoptionApplication::reject);
    }

    private AdoptionApplication findApplication(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
    }

    private ApplicationResponse toResponse(AdoptionApplication application) {
        List<Instant> visitTimes = application.getHomeVisits().stream()
                .map(HomeVisit::getScheduledAt)
                .sorted()
                .toList();
        return new ApplicationResponse(
                application.getId(),
                application.getPet().getId(),
                application.getStatus(),
                visitTimes,
                application.getCreatedAt(),
                application.getDecidedAt());
    }
}
