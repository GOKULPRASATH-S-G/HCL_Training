package com.petportal.service;

import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.strategy.VaccineScheduleStrategy.VaccineDose;
import com.petportal.dto.VaccinationDtos.RecordVaccinationRequest;
import com.petportal.dto.VaccinationDtos.UpdateVaccinationRequest;
import com.petportal.dto.VaccinationDtos.VaccinationResponse;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.model.Vaccination;
import com.petportal.repository.VaccinationRepository;

@Service
public class VaccinationService {

    private static final Logger log = LoggerFactory.getLogger(VaccinationService.class);

    private final VaccinationRepository vaccinationRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;
    private final VaccineScheduleService scheduleService;

    public VaccinationService(VaccinationRepository vaccinationRepository, PetRepository petRepository,
            VetRepository vetRepository, VaccineScheduleService scheduleService) {
        this.vaccinationRepository = vaccinationRepository;
        this.petRepository = petRepository;
        this.vetRepository = vetRepository;
        this.scheduleService = scheduleService;
    }

    /** FR6: a vet records a vaccine dose. */
    @Transactional
    public VaccinationResponse record(Long petId, RecordVaccinationRequest request) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", petId));
        Vet vet = vetRepository.findById(request.vetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.vetId()));
        Vaccination vaccination = vaccinationRepository.save(
                new Vaccination(pet, vet, request.vaccineName(), request.administeredOn(), request.nextDueOn()));
        log.info("Vaccination {} recorded for pet {}", vaccination.getId(), petId);
        return toResponse(vaccination);
    }

    @Transactional
    public VaccinationResponse update(Long petId, Long id, UpdateVaccinationRequest request) {
        Vaccination vaccination = findVaccinationForPet(petId, id);
        vaccination.updateDetails(request.vaccineName(), request.administeredOn(), request.nextDueOn());
        Vaccination saved = vaccinationRepository.save(vaccination);
        log.info("Vaccination {} updated for pet {}", id, petId);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long petId, Long id) {
        Vaccination vaccination = findVaccinationForPet(petId, id);
        vaccinationRepository.delete(vaccination);
        log.info("Vaccination {} deleted for pet {}", id, petId);
    }

    /** The planned protocol for a pet, chosen by species through the strategy registry. */
    @Transactional(readOnly = true)
    public List<VaccineDose> schedule(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", petId));
        return scheduleService.plannedFor(pet);
    }

    private Vaccination findVaccinationForPet(Long petId, Long id) {
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet", petId);
        }
        return vaccinationRepository.findByIdAndPetId(id, petId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination", id));
    }

    private VaccinationResponse toResponse(Vaccination vaccination) {
        return new VaccinationResponse(
                vaccination.getId(),
                vaccination.getPet().getId(),
                vaccination.getVaccineName(),
                vaccination.getAdministeredOn(),
                vaccination.getNextDueOn(),
                vaccination.getReminderSentAt());
    }
}
