package com.petportal.service;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.common.exception.UnauthenticatedException;
import com.petportal.dto.ClinicDtos.AppointmentResponse;
import com.petportal.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.dto.ClinicDtos.UpdateAppointmentRequest;
import com.petportal.dto.ClinicDtos.VisitResponse;
import com.petportal.dto.PageResponse;
import com.petportal.model.AppUser;
import com.petportal.model.Appointment;
import com.petportal.model.Owner;
import com.petportal.model.Pet;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.model.VisitRecord;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.AppointmentRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.PetRepository;
import com.petportal.repository.VetRepository;
import com.petportal.repository.VisitRecordRepository;
import com.petportal.security.AuthenticatedUser;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR5 and FR6: appointment booking and visit records. */
@Service
public class ClinicService {

    public static final String DEFAULT_SORT_PROPERTY = "visitedAt";
    private static final List<String> ALLOWED_VISIT_SORT_PROPERTIES = List.of(DEFAULT_SORT_PROPERTY);
    private static final Sort DEFAULT_VISIT_SORT = Sort.by(Sort.Direction.DESC, DEFAULT_SORT_PROPERTY);
    private static final String RESOURCE_PET = "Pet";
    private static final String OWNERSHIP_VIOLATION_PREFIX = "The requested owner does not hold pet ";
    private static final String VET_DOUBLE_BOOKED_MESSAGE = "Vet %d already has an appointment at that time";

    private final AppointmentRepository appointmentRepository;
    private final VisitRecordRepository visitRecordRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;
    private final OwnerRepository ownerRepository;
    private final AppUserRepository appUserRepository;

    public ClinicService(AppointmentRepository appointmentRepository, VisitRecordRepository visitRecordRepository,
            PetRepository petRepository, VetRepository vetRepository, OwnerRepository ownerRepository,
            AppUserRepository appUserRepository) {
        this.appointmentRepository = appointmentRepository;
        this.visitRecordRepository = visitRecordRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
        this.ownerRepository = ownerRepository;
        this.appUserRepository = appUserRepository;
    }

    /** FR5: an owner books a vet appointment for a pet they own (IDOR check). */
    @Transactional
    public AppointmentResponse book(Long userId, BookAppointmentRequest request) {
        if (userId == null) {
            throw new UnauthenticatedException("A valid access token is required.");
        }
        AppUser caller = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_PET, request.petId()));
        Owner owner = resolveBookingOwner(caller, pet);
        Vet vet = vetRepository.findById(request.vetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.vetId()));
        if (appointmentRepository.existsByVetIdAndScheduledAt(vet.getId(), request.scheduledAt())) {
            throw new BusinessRuleViolationException(VET_DOUBLE_BOOKED_MESSAGE.formatted(vet.getId()));
        }
        Appointment appointment = appointmentRepository.save(
                new Appointment(pet, owner, vet, request.scheduledAt(), request.reason()));
        return toAppointmentResponse(appointment);
    }

    private Owner resolveBookingOwner(AppUser caller, Pet pet) {
        Owner petOwner = pet.getOwner();
        if (caller.getRole() == Role.ADOPTER) {
            return verifyAdopterOwnsPet(caller.getId(), pet);
        }
        if (petOwner == null) {
            throw new OwnershipViolationException(OWNERSHIP_VIOLATION_PREFIX + pet.getId());
        }
        return petOwner;
    }

    @Transactional
    public AppointmentResponse reschedule(Long id, AuthenticatedUser caller, UpdateAppointmentRequest request) {
        Appointment appointment = findAppointmentOrThrow(id);
        verifyAdopterAppointmentOwnership(appointment, caller);
        Long vetId = appointment.getVet().getId();
        if (appointmentRepository.existsByVetIdAndScheduledAtAndIdNot(vetId, request.scheduledAt(), id)) {
            throw new BusinessRuleViolationException(VET_DOUBLE_BOOKED_MESSAGE.formatted(vetId));
        }
        appointment.reschedule(request.scheduledAt(), request.reason());
        return toAppointmentResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public void cancelAppointment(Long id, AuthenticatedUser caller) {
        Appointment appointment = findAppointmentOrThrow(id);
        verifyAdopterAppointmentOwnership(appointment, caller);
        appointmentRepository.delete(appointment);
    }

    private void verifyAdopterAppointmentOwnership(Appointment appointment, AuthenticatedUser caller) {
        if (caller.role() == Role.ADOPTER) {
            verifyAdopterOwnsPet(caller.id(), appointment.getPet());
        }
    }

    private Owner verifyAdopterOwnsPet(Long userId, Pet pet) {
        Owner actingOwner = ownerRepository.findByUserId(userId).orElse(null);
        Owner petOwner = pet.getOwner();
        if (petOwner == null || actingOwner == null || !petOwner.getId().equals(actingOwner.getId())) {
            throw new OwnershipViolationException(OWNERSHIP_VIOLATION_PREFIX + pet.getId());
        }
        return actingOwner;
    }

    private Appointment findAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
    }

    private AppointmentResponse toAppointmentResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPet().getId(),
                appointment.getVet().getId(),
                appointment.getScheduledAt(),
                appointment.getReason());
    }

    /** FR6: a vet records visit notes for a pet. */
    @Transactional
    public VisitResponse recordVisit(Long petId, RecordVisitRequest request) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_PET, petId));
        Vet vet = vetRepository.findById(request.vetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.vetId()));
        VisitRecord visit = visitRecordRepository.save(new VisitRecord(pet, vet, request.notes()));
        return toResponse(visit);
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> visits(Long petId, AuthenticatedUser caller) {
        verifyPetVisitAccess(petId, caller);
        return visitRecordRepository.findByPetIdOrderByVisitedAtDesc(petId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<VisitResponse> visitsPage(Long petId, AuthenticatedUser caller, Pageable pageable) {
        verifyPetVisitAccess(petId, caller);
        Pageable normalized = PaginationSupport.normalize(pageable, ALLOWED_VISIT_SORT_PROPERTIES, DEFAULT_VISIT_SORT);
        Page<VisitResponse> page = visitRecordRepository.findByPetId(petId, normalized).map(this::toResponse);
        return PageResponse.from(page);
    }

    private void verifyPetVisitAccess(Long petId, AuthenticatedUser caller) {
        if (caller.role() == Role.ADOPTER) {
            Pet pet = petRepository.findById(petId)
                    .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_PET, petId));
            verifyAdopterOwnsPet(caller.id(), pet);
            return;
        }
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException(RESOURCE_PET, petId);
        }
    }

    private VisitResponse toResponse(VisitRecord visit) {
        return new VisitResponse(visit.getId(), visit.getPet().getId(), visit.getVet().getId(),
                visit.getNotes(), visit.getVisitedAt());
    }
}
