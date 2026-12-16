package com.petportal.pet;

import com.petportal.pet.dto.PetDtos.CreatePetRequest;
import com.petportal.pet.dto.PetDtos.PetResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
            @RequestParam(required = false) PetSpecies species,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return petService.search(species, status, pageable);
    }

    @Operation(summary = "Get pet details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet found"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @GetMapping("/{id}")
    public PetResponse get(@PathVariable Long id) {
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
    public ResponseEntity<PetResponse> create(@Valid @RequestBody CreatePetRequest request) {
        PetResponse created = petService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + created.id())).body(created);
    }
}
