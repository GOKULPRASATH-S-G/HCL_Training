package com.petportal.service;

import com.petportal.repository.AdoptionApplicationRepository;
import com.petportal.repository.AppointmentRepository;
import com.petportal.repository.VisitRecordRepository;
import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.dto.PageResponse;
import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.dto.PetDtos.PatchPetRequest;
import com.petportal.dto.PetDtos.PetResponse;
import com.petportal.dto.PetDtos.UpdatePetRequest;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.repository.VaccinationRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.factory.PetProfileFactory;
import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.PetStatus;
import com.petportal.repository.PetRepository;

@Service
public class PetService {

    private static final String DEFAULT_SORT_PROPERTY = "id";
    private static final List<String> ALLOWED_SORT_PROPERTIES = List.of("name", "species", "birthDate");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, DEFAULT_SORT_PROPERTY);
    private static final String DELETE_BLOCKED_TEMPLATE = "Pet %d has %s history and cannot be deleted.";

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
    public PageResponse<PetResponse> search(PetSpecies species, String statusCode, Pageable pageable) {
        Pageable normalized = PaginationSupport.normalize(pageable, ALLOWED_SORT_PROPERTIES, DEFAULT_SORT);
        PetStatus status = (statusCode == null || statusCode.isBlank())
                ? null
                : PetStatus.fromCode(statusCode.trim().toUpperCase(Locale.ROOT));
        Page<PetResponse> page = petRepository.search(species, status, normalized).map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PetResponse get(Long id) {
        return toResponse(findPetOrThrow(id));
    }

    @Transactional
    public PetResponse update(Long id, UpdatePetRequest request) {
        Pet pet = findPetOrThrow(id);
        Set<String> traits = petProfileFactory.normalizeTraits(request.traits());
        pet.updateDetails(
                request.name().trim(),
                request.breed(),
                request.birthDate(),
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
        Set<String> traits = request.traits() != null
                ? petProfileFactory.normalizeTraits(request.traits())
                : pet.getTraits();
        String photoUrl = request.photoUrl() != null ? request.photoUrl() : pet.getPhotoUrl();

        pet.updateDetails(name, breed, birthDate, traits, photoUrl);
        return toResponse(petRepository.save(pet));
    }

    @Transactional
    public void delete(Long id) {
        Pet pet = findPetOrThrow(id);
        if (adoptionApplicationRepository.existsByPetId(id) || !pet.isOpenForAdoption() || pet.getOwner() != null) {
            throw new BusinessRuleViolationException(DELETE_BLOCKED_TEMPLATE.formatted(id, "adoption"));
        }
        if (appointmentRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException(DELETE_BLOCKED_TEMPLATE.formatted(id, "appointment"));
        }
        if (visitRecordRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException(DELETE_BLOCKED_TEMPLATE.formatted(id, "visit record"));
        }
        if (vaccinationRepository.existsByPetId(id)) {
            throw new BusinessRuleViolationException(DELETE_BLOCKED_TEMPLATE.formatted(id, "vaccination"));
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
                pet.getStatus().code(),
                pet.getShelter().getId(),
                pet.getPhotoUrl(),
                new TreeSet<>(pet.getTraits()));
    }
}
