package com.petportal.shelter.service;

import com.petportal.shelter.dto.ShelterRequest;
import com.petportal.shelter.dto.ShelterResponse;
import com.petportal.shelter.entity.Shelter;
import com.petportal.shelter.exception.DuplicateResourceException;
import com.petportal.shelter.exception.ResourceNotFoundException;
import com.petportal.shelter.repository.ShelterRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ShelterService {

    private final ShelterRepository repository;

    public ShelterService(ShelterRepository repository) {
        this.repository = repository;
    }

    public ShelterResponse create(ShelterRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("A shelter with this email already exists");
        }

        Shelter shelter = new Shelter();
        applyRequest(shelter, request);
        return toResponse(repository.save(shelter));
    }

    @Transactional(readOnly = true)
    public ShelterResponse getById(Long id) {
        return toResponse(findShelter(id));
    }

    @Transactional(readOnly = true)
    public Page<ShelterResponse> getAll(String city, int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be 0 or greater and size must be between 1 and 100");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Shelter> shelters = (city == null || city.isBlank())
                ? repository.findAll(pageable)
                : repository.findByCityContainingIgnoreCase(city, pageable);

        return shelters.map(this::toResponse);
    }

    public ShelterResponse update(Long id, ShelterRequest request) {
        Shelter shelter = findShelter(id);
        repository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("A shelter with this email already exists");
            }
        });
        applyRequest(shelter, request);
        return toResponse(repository.save(shelter));
    }

    public void deactivate(Long id) {
        Shelter shelter = findShelter(id);
        shelter.setActive(false);
        repository.save(shelter);
    }

    private Shelter findShelter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));
    }

    private void applyRequest(Shelter shelter, ShelterRequest request) {
        shelter.setName(request.name());
        shelter.setAddress(request.address());
        shelter.setCity(request.city());
        shelter.setEmail(request.email());
        shelter.setPhone(request.phone());
    }

    private ShelterResponse toResponse(Shelter shelter) {
        return new ShelterResponse(
                shelter.getId(), shelter.getName(), shelter.getAddress(),
                shelter.getCity(), shelter.getEmail(), shelter.getPhone(),
                shelter.isActive(), shelter.getCreatedAt()
        );
    }
}
