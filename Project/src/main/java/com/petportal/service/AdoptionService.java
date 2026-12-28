package com.petportal.service;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.common.exception.UnauthenticatedException;
import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.dto.PageResponse;
import com.petportal.model.AdoptionApplication;
import com.petportal.model.AdoptionCertificate;
import com.petportal.model.AppUser;
import com.petportal.model.ApplicationStatus;
import com.petportal.model.HomeVisit;
import com.petportal.model.Owner;
import com.petportal.model.Pet;
import com.petportal.model.Role;
import com.petportal.repository.AdoptionApplicationRepository;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.security.AuthenticatedUser;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR2-FR4: applications, review, home visits and approval. Logs contain IDs only, never personal data. */
@Service
public class AdoptionService {

    public static final String DEFAULT_SORT_PROPERTY = "createdAt";
    private static final List<String> ALLOWED_SORT_PROPERTIES = List.of("createdAt", "status");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, DEFAULT_SORT_PROPERTY);

    private static final Logger log = LoggerFactory.getLogger(AdoptionService.class);
    private static final Set<ApplicationStatus> OPEN_STATUSES = EnumSet.of(
            ApplicationStatus.SUBMITTED,
            ApplicationStatus.UNDER_REVIEW,
            ApplicationStatus.HOME_VISIT_SCHEDULED);

    private final AdoptionApplicationRepository applicationRepository;
    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final AppUserRepository appUserRepository;

    public AdoptionService(AdoptionApplicationRepository applicationRepository, PetRepository petRepository,
            OwnerRepository ownerRepository, AppUserRepository appUserRepository) {
        this.applicationRepository = applicationRepository;
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public ApplicationResponse submit(Long userId, SubmitApplicationRequest request) {
        if (userId == null) {
            throw new UnauthenticatedException("Authentication is required.");
        }
        AppUser caller = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.petId()));
        if (!pet.isOpenForAdoption()) {
            throw new BusinessRuleViolationException("Pet " + pet.getId() + " is not open for adoption");
        }
        Owner applicant = ownerRepository.findByUserId(userId)
                .orElseGet(() -> linkOrCreateOwner(caller));
        AdoptionApplication application = applicationRepository.save(
                new AdoptionApplication(pet, applicant, request.homeDescription()));
        log.info("Application {} submitted for pet {}", application.getId(), pet.getId());
        return toResponse(application);
    }

    private Owner linkOrCreateOwner(AppUser caller) {
        return ownerRepository.findByEmailIgnoreCase(caller.getEmail())
                .map(existing -> {
                    existing.setUser(caller);
                    return ownerRepository.save(existing);
                })
                .orElseGet(() -> ownerRepository.save(
                        new Owner(caller.getFullName(), caller.getEmail(), caller.getPhone(), caller)));
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> list(ApplicationStatus status, Pageable pageable) {
        Pageable normalized = PaginationSupport.normalize(pageable, ALLOWED_SORT_PROPERTIES, DEFAULT_SORT);
        Page<AdoptionApplication> page = (status == null)
                ? applicationRepository.findAll(normalized)
                : applicationRepository.findByStatus(status, normalized);
        return PageResponse.from(page.map(this::toResponse));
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
    public ApplicationResponse get(Long applicationId, AuthenticatedUser caller) {
        AdoptionApplication application = findApplication(applicationId);
        verifyStaffOrOwningAdopter(application, caller);
        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public AdoptionCertificate certificate(Long applicationId, AuthenticatedUser caller) {
        AdoptionApplication application = findApplication(applicationId);
        verifyStaffOrOwningAdopter(application, caller);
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

    private void verifyStaffOrOwningAdopter(AdoptionApplication application, AuthenticatedUser caller) {
        if (caller.role() == Role.ADMIN || caller.role() == Role.SHELTER_STAFF) {
            return;
        }
        if (caller.role() == Role.ADOPTER) {
            AppUser ownerUser = application.getApplicant().getUser();
            if (ownerUser != null && ownerUser.getId().equals(caller.id())) {
                return;
            }
        }
        throw new OwnershipViolationException("You do not have permission to access this application.");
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
