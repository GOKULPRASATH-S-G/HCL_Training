package com.petportal.pet;

import com.petportal.adoption.AdoptionApplicationRepository;
import com.petportal.clinic.AppointmentRepository;
import com.petportal.clinic.VisitRecordRepository;
import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.pet.dto.PetDtos.CreatePetRequest;
import com.petportal.pet.dto.PetDtos.PatchPetRequest;
import com.petportal.pet.dto.PetDtos.PetResponse;
import com.petportal.pet.dto.PetDtos.UpdatePetRequest;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import com.petportal.vaccination.VaccinationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final ShelterRepository shelterRepository;
    private final PetProfileFactory petProfileFactory;
    private final AdoptionApplicationRepository adoptionApplicationRepository;
    private final AppointmentRepository appointmentRepository;
    private final VisitRecordRepository visitRecordRepository;
    private final VaccinationRepository vaccinationRepository;

    public PetService(PetRepository petRepository, ShelterRepository shelterRepository,
            PetProfileFactory petProfileFactory, AdoptionApplicationRepository adoptionApplicationRepository,
            AppointmentRepository appointmentRepository, VisitRecordRepository visitRecordRepository,
            VaccinationRepository vaccinationRepository) {
        this.petRepository = petRepository;
        this.shelterRepository = shelterRepository;
        this.petProfileFactory = petProfileFactory;
        this.adoptionApplicationRepository = adoptionApplicationRepository;
        this.appointmentRepository = appointmentRepository;
        this.visitRecordRepository = visitRecordRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    @Transactional
    public PetResponse create(CreatePetRequest request) {
        Shelter shelter = shelterRepository.findById(request.shelterId())
                .orElseThrow(() -> new ResourceNotFoundException("Shelter", request.shelterId()));
        Pet pet = petRepository.save(petProfileFactory.create(request, shelter));
        return toResponse(pet);
    }

    @Transactional(readOnly = true)
    public Page<PetResponse> search(PetSpecies species, String statusCode, Pageable pageable) {
        PetStatus status = (statusCode == null || statusCode.isBlank())
                ? null
                : PetStatus.fromCode(statusCode.trim().toUpperCase(Locale.ROOT));
        return petRepository.search(species, status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PetResponse get(Long id) {
        return toResponse(findPetOrThrow(id));
    }

    @Transactional
    public PetResponse update(Long id, UpdatePetRequest request) {
        Pet pet = findPetOrThrow(id);
        BigDecimal fee = petProfileFactory.resolveAdoptionFee(request.adoptionFee(), pet.getSpecies());
        Set<String> traits = petProfileFactory.normalizeTraits(request.traits());
        pet.updateDetails(
                request.name().trim(),
                request.breed(),
                request.birthDate(),
                fee,
                traits,
                request.photoUrl());
        return toResponse(petRepository.save(pet));
    }

    @Transactional
    public PetResponse patch(Long id, PatchPetRequest request) {
        Pet pet = findPetOrThrow(id);
        String name = request.name() != null ? request.name().trim() : pet.getName();
        String breed = request.breed() != null ? request.breed() : pet.getBreed();
        LocalDate birthDate = request.birthDate() != null ? request.birthDate() : pet.getBirthDate();
        BigDecimal fee = request.adoptionFee() != null
                ? petProfileFactory.scaleFee(request.adoptionFee())
                : pet.getAdoptionFee();
        Set<String> traits = request.traits() != null
                ? petProfileFactory.normalizeTraits(request.traits())
                : pet.getTraits();
        String photoUrl = request.photoUrl() != null ? request.photoUrl() : pet.getPhotoUrl();

        pet.updateDetails(name, breed, birthDate, fee, traits, photoUrl);
        return toResponse(petRepository.save(pet));
    }

    @Transactional
    public void delete(Long id) {
        Pet pet = findPetOrThrow(id);
        if (adoptionApplicationRepository.existsByPetId(id) || !pet.isOpenForAdoption() || pet.getOwner() != null) {
            throw new BusinessRuleViolationException("Pet " + id + " has adoption history and cannot be deleted.");
        }
        if (appointmentRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException("Pet " + id + " has appointment history and cannot be deleted.");
        }
        if (visitRecordRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException("Pet " + id + " has visit record history and cannot be deleted.");
        }
        if (vaccinationRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException("Pet " + id + " has vaccination history and cannot be deleted.");
        }
        petRepository.delete(pet);
    }

    private Pet findPetOrThrow(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));
    }

    private PetResponse toResponse(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getAdoptionFee(),
                pet.getStatus().code(),
                pet.getShelter().getId(),
                pet.getPhotoUrl(),
                new TreeSet<>(pet.getTraits()));
    }
}
