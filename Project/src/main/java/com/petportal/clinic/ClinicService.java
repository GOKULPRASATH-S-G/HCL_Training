package com.petportal.clinic;

import com.petportal.clinic.dto.ClinicDtos.AppointmentResponse;
import com.petportal.clinic.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.clinic.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.clinic.dto.ClinicDtos.UpdateAppointmentRequest;
import com.petportal.clinic.dto.ClinicDtos.VisitResponse;
import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.OwnershipViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.owner.Owner;
import com.petportal.pet.Pet;
import com.petportal.pet.PetRepository;
import com.petportal.vet.Vet;
import com.petportal.vet.VetRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR5 and FR6: appointment booking and visit records. */
@Service
public class ClinicService {

    private final AppointmentRepository appointmentRepository;
    private final VisitRecordRepository visitRecordRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;

    public ClinicService(AppointmentRepository appointmentRepository, VisitRecordRepository visitRecordRepository,
            PetRepository petRepository, VetRepository vetRepository) {
        this.appointmentRepository = appointmentRepository;
        this.visitRecordRepository = visitRecordRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
    }

    /** FR5: an owner books a vet appointment for a pet they own (IDOR check). */
    @Transactional
    public AppointmentResponse book(BookAppointmentRequest request) {
        Pet pet = petRepository.findById(request.petId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.petId()));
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
        appointmentRepository.delete(appointment);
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
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet", petId);
        }
        return visitRecordRepository.findByPetIdOrderByVisitedAtDesc(petId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<VisitResponse> visitsPage(Long petId, Pageable pageable) {
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet", petId);
        }
        return visitRecordRepository.findByPetId(petId, pageable).map(this::toResponse);
    }

    private VisitResponse toResponse(VisitRecord visit) {
        return new VisitResponse(visit.getId(), visit.getPet().getId(), visit.getVet().getId(),
                visit.getNotes(), visit.getVisitedAt());
    }
}
