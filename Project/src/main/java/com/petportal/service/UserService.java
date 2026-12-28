package com.petportal.service;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.dto.PageResponse;
import com.petportal.dto.UserDtos.CreateUserRequest;
import com.petportal.dto.UserDtos.PatchUserRequest;
import com.petportal.dto.UserDtos.UpdateUserRequest;
import com.petportal.dto.UserDtos.UserResponse;
import com.petportal.model.Vet;
import com.petportal.repository.VetRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.repository.AppUserRepository;

/** CRUD operations for demo role-assignment users. */
@Service
public class UserService {

    public static final String DEFAULT_SORT_PROPERTY = "id";
    private static final List<String> ALLOWED_SORT_PROPERTIES =
            List.of("id", "email", "fullName", "role", "createdAt");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, DEFAULT_SORT_PROPERTY);

    private final AppUserRepository appUserRepository;
    private final VetRepository vetRepository;
    private final ShelterRepository shelterRepository;

    public UserService(AppUserRepository appUserRepository,
            VetRepository vetRepository,
            ShelterRepository shelterRepository) {
        this.appUserRepository = appUserRepository;
        this.vetRepository = vetRepository;
        this.shelterRepository = shelterRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> search(Role role, Pageable pageable) {
        Pageable normalized = PaginationSupport.normalize(pageable, ALLOWED_SORT_PROPERTIES, DEFAULT_SORT);
        Page<UserResponse> page = appUserRepository.search(role, normalized).map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return toResponse(findUserOrThrow(id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        ensureEmailUnique(normalizedEmail, null);
        Vet vet = resolveVet(request.vetId());
        Shelter shelter = resolveShelter(request.shelterId());

        AppUser user = new AppUser(normalizedEmail, request.fullName().trim(), request.role(), vet, shelter);
        return toResponse(appUserRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        AppUser user = findUserOrThrow(id);
        String normalizedEmail = normalizeEmail(request.email());
        ensureEmailUnique(normalizedEmail, id);
        Vet vet = resolveVet(request.vetId());
        Shelter shelter = resolveShelter(request.shelterId());

        user.updateDetails(normalizedEmail, request.fullName().trim(), request.role(), vet, shelter);
        return toResponse(appUserRepository.save(user));
    }

    @Transactional
    public UserResponse patch(Long id, PatchUserRequest request) {
        AppUser user = findUserOrThrow(id);
        String email = request.email() != null ? normalizeEmail(request.email()) : user.getEmail();
        if (request.email() != null) {
            ensureEmailUnique(email, id);
        }
        String fullName = request.fullName() != null ? request.fullName().trim() : user.getFullName();
        Role role = request.role() != null ? request.role() : user.getRole();
        Vet vet = request.vetId() != null ? resolveVet(request.vetId()) : user.getVet();
        Shelter shelter = request.shelterId() != null ? resolveShelter(request.shelterId()) : user.getShelter();

        user.updateDetails(email, fullName, role, vet, shelter);
        return toResponse(appUserRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        AppUser user = findUserOrThrow(id);
        appUserRepository.delete(user);
    }

    private AppUser findUserOrThrow(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private Vet resolveVet(Long vetId) {
        return vetId == null ? null : vetRepository.findById(vetId)
                .orElseThrow(() -> new ResourceNotFoundException("Vet", vetId));
    }

    private Shelter resolveShelter(Long shelterId) {
        return shelterId == null ? null : shelterRepository.findById(shelterId)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter", shelterId));
    }

    private void ensureEmailUnique(String normalizedEmail, Long excludeUserId) {
        boolean exists = excludeUserId == null
                ? appUserRepository.existsByEmailIgnoreCase(normalizedEmail)
                : appUserRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, excludeUserId);
        if (exists) {
            throw new BusinessRuleViolationException("A user with email '" + normalizedEmail + "' already exists.");
        }
    }

    private static String normalizeEmail(String rawEmail) {
        return rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getVet() != null ? user.getVet().getId() : null,
                user.getShelter() != null ? user.getShelter().getId() : null);
    }
}
