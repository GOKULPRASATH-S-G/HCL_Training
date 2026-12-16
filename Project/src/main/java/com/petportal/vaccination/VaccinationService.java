package com.petportal.vaccination;

import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.pet.Pet;
import com.petportal.pet.PetRepository;
import com.petportal.vaccination.VaccineScheduleStrategy.VaccineDose;
import com.petportal.vaccination.dto.VaccinationDtos.RecordVaccinationRequest;
import com.petportal.vaccination.dto.VaccinationDtos.VaccinationResponse;
import com.petportal.vet.Vet;
import com.petportal.vet.VetRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return new VaccinationResponse(vaccination.getId(), pet.getId(), vaccination.getVaccineName(),
                vaccination.getAdministeredOn(), vaccination.getNextDueOn(), vaccination.getReminderSentAt());
    }

    /** The planned protocol for a pet, chosen by species through the strategy registry. */
    @Transactional(readOnly = true)
    public List<VaccineDose> schedule(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", petId));
        return scheduleService.plannedFor(pet);
    }
}
