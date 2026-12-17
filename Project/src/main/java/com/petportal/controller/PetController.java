package com.petportal.controller;

import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.dto.PetDtos.PatchPetRequest;
import com.petportal.dto.PetDtos.PetResponse;
import com.petportal.dto.PetDtos.UpdatePetRequest;
import com.petportal.common.web.AllowedRoles;
import com.petportal.model.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.petportal.model.PetSpecies;
import com.petportal.service.PetService;

@RestController
@RequestMapping("/api/v1/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    /** FR1 / FR2: list and filter pets. Example: GET /api/v1/pets?species=DOG&status=AVAILABLE&size=20 */
    @Operation(summary = "List and filter pets with pagination")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of matching pets"),
            @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameter")
    })
    @GetMapping
    public Page<PetResponse> list(
            @RequestParam(name = "species", required = false) PetSpecies species,
            @RequestParam(name = "status", required = false) String status,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return petService.search(species, status, pageable);
    }

    @Operation(summary = "Get pet details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet found"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @GetMapping("/{id}")
    public PetResponse get(@PathVariable("id") Long id) {
        return petService.get(id);
    }

    /** FR1: staff adds a pet to a shelter listing. */
    @Operation(summary = "Create a new pet listing")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pet created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error"),
            @ApiResponse(responseCode = "404", description = "Shelter not found")
    })
    @PostMapping
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ResponseEntity<PetResponse> create(@Valid @RequestBody CreatePetRequest request) {
        PetResponse created = petService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + created.id())).body(created);
    }

    @Operation(summary = "Replace editable pet listing fields")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet updated"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PutMapping("/{id}")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public PetResponse update(@PathVariable("id") Long id, @Valid @RequestBody UpdatePetRequest request) {
        return petService.update(id, request);
    }

    @Operation(summary = "Partially update editable pet listing fields")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet updated"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PatchMapping("/{id}")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public PetResponse patch(@PathVariable("id") Long id, @Valid @RequestBody PatchPetRequest request) {
        return petService.patch(id, request);
    }

    @Operation(summary = "Delete a pet with no adoption or clinic history")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pet deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "409", description = "Pet has history and cannot be deleted")
    })
    @DeleteMapping("/{id}")
    @AllowedRoles({Role.SHELTER_STAFF, Role.ADMIN})
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        petService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
