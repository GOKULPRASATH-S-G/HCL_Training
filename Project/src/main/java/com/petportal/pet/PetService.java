package com.petportal.pet;

import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.pet.dto.PetDtos.CreatePetRequest;
import com.petportal.pet.dto.PetDtos.PetResponse;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import java.util.Locale;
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

    public PetService(PetRepository petRepository, ShelterRepository shelterRepository,
            PetProfileFactory petProfileFactory) {
        this.petRepository = petRepository;
        this.shelterRepository = shelterRepository;
        this.petProfileFactory = petProfileFactory;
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
        return petRepository.findById(id)
                .map(this::toResponse)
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
