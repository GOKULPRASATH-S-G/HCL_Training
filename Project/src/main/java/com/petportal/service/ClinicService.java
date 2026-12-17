package com.petportal.service;

import com.petportal.dto.ClinicDtos.AppointmentResponse;
import com.petportal.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.dto.ClinicDtos.UpdateAppointmentRequest;
import com.petportal.dto.ClinicDtos.VisitResponse;
import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.model.Owner;
import com.petportal.repository.OwnerRepository;
import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.common.web.CurrentUserProvider;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.model.Appointment;
import com.petportal.model.VisitRecord;
import com.petportal.repository.AppointmentRepository;
import com.petportal.repository.VisitRecordRepository;

/** FR5 and FR6: appointment booking and visit records. */
@Service
public class ClinicService {

    private final AppointmentRepository appointmentRepository;
    private final VisitRecordRepository visitRecordRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;
    private final OwnerRepository ownerRepository;
    private final CurrentUserProvider currentUserProvider;

    public ClinicService(AppointmentRepository appointmentRepository, VisitRecordRepository visitRecordRepository,
            PetRepository petRepository, VetRepository vetRepository, OwnerRepository ownerRepository,
            CurrentUserProvider currentUserProvider) {
        this.appointmentRepository = appointmentRepository;
        this.visitRecordRepository = visitRecordRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
        this.ownerRepository = ownerRepository;
        this.currentUserProvider = currentUserProvider;
    }

    /** FR5: an owner books a vet appointment for a pet they own (IDOR check). */
    @Transactional
    public AppointmentResponse book(BookAppointmentRequest request) {
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.petId()));
        currentUserProvider.currentUser()
                .filter(user -> user.getRole() == Role.ADOPTER)
                .ifPresent(adopter -> {
                    Owner actingOwner = ownerRepository.findByEmailIgnoreCase(adopter.getEmail()).orElse(null);
                    if (actingOwner == null || !actingOwner.getId().equals(request.ownerId())) {
                        throw new OwnershipViolationException("The requested owner does not hold pet " + pet.getId());
                    }
                });
        Owner owner = pet.getOwner();
        if (owner == null || !owner.getId().equals(request.ownerId())) {
            throw new OwnershipViolationException("The requested owner does not hold pet " + pet.getId());
        }
        Vet vet = vetRepository.findById(request.vetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.vetId()));
        if (appointmentRepository.existsByVetIdAndScheduledAt(vet.getId(), request.scheduledAt())) {
            throw new BusinessRuleViolationException("Vet " + vet.getId() + " already has an appointment at that time");
        }
        Appointment appointment = appointmentRepository.save(
                new Appointment(pet, owner, vet, request.scheduledAt(), request.reason()));
        return toAppointmentResponse(appointment);
    }

    @Transactional
    public AppointmentResponse reschedule(Long id, UpdateAppointmentRequest request) {
        Appointment appointment = findAppointmentOrThrow(id);
        verifyAdopterAppointmentOwnership(appointment);
        Long vetId = appointment.getVet().getId();
        if (appointmentRepository.existsByVetIdAndScheduledAtAndIdNot(vetId, request.scheduledAt(), id)) {
            throw new BusinessRuleViolationException("Vet " + vetId + " already has an appointment at that time");
        }
        appointment.reschedule(request.scheduledAt(), request.reason());
        return toAppointmentResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = findAppointmentOrThrow(id);
        verifyAdopterAppointmentOwnership(appointment);
        appointmentRepository.delete(appointment);
    }

    private void verifyAdopterAppointmentOwnership(Appointment appointment) {
        currentUserProvider.currentUser()
                .filter(user -> user.getRole() == Role.ADOPTER)
                .ifPresent(adopter -> {
                    Owner owner = appointment.getPet().getOwner();
                    if (owner == null || !owner.getEmail().equalsIgnoreCase(adopter.getEmail())) {
                        throw new OwnershipViolationException(
                                "The requested owner does not hold pet " + appointment.getPet().getId());
                    }
                });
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
                .orElseThrow(() -> new ResourceNotFoundException("Pet", petId));
        Vet vet = vetRepository.findById(request.vetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.vetId()));
        VisitRecord visit = visitRecordRepository.save(new VisitRecord(pet, vet, request.notes()));
        return toResponse(visit);
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> visits(Long petId) {
        verifyPetVisitAccess(petId);
        return visitRecordRepository.findByPetIdOrderByVisitedAtDesc(petId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<VisitResponse> visitsPage(Long petId, Pageable pageable) {
        verifyPetVisitAccess(petId);
        return visitRecordRepository.findByPetId(petId, pageable).map(this::toResponse);
    }

    private void verifyPetVisitAccess(Long petId) {
        boolean isAdopter = currentUserProvider.currentUser()
                .map(user -> user.getRole() == Role.ADOPTER)
                .orElse(false);
        if (isAdopter) {
            Pet pet = petRepository.findById(petId)
                    .orElseThrow(() -> new ResourceNotFoundException("Pet", petId));
            String adopterEmail = currentUserProvider.currentUser().orElseThrow().getEmail();
            Owner owner = pet.getOwner();
            if (owner == null || !owner.getEmail().equalsIgnoreCase(adopterEmail)) {
                throw new OwnershipViolationException("The requested owner does not hold pet " + pet.getId());
            }
            return;
        }
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet", petId);
        }
    }

    private VisitResponse toResponse(VisitRecord visit) {
        return new VisitResponse(visit.getId(), visit.getPet().getId(), visit.getVet().getId(),
                visit.getNotes(), visit.getVisitedAt());
    }
}
