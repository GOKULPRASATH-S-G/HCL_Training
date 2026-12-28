package com.petportal.controller;

import com.petportal.dto.PageResponse;
import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.dto.PetDtos.PatchPetRequest;
import com.petportal.dto.PetDtos.PetResponse;
import com.petportal.dto.PetDtos.UpdatePetRequest;
import com.petportal.model.PetSpecies;
import com.petportal.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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

@Tag(name = "Pets", description = "Public pet catalog browsing and staff-managed pet listing lifecycle")
@RestController
@RequestMapping("/api/v1/pets")
@Validated
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    /** FR1 / FR2: list and filter pets. Example: GET /api/v1/pets?species=DOG&status=AVAILABLE&size=20 */
    @Operation(
            summary = "List and filter pets with pagination",
            description = "Public (no authentication required). Returns a 0-based PageResponse of PetResponse records "
                    + "filtered optionally by species and status, sorted by name, species, or birthDate.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of matching pets returned"),
            @ApiResponse(responseCode = "400", description = "Invalid filter, pagination, or sort parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @SecurityRequirements()
    @GetMapping
    public PageResponse<PetResponse> list(
            @RequestParam(name = "species", required = false) PetSpecies species,
            @RequestParam(name = "status", required = false) String status,
            @ParameterObject @PageableDefault(size = PageResponse.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return petService.search(species, status, pageable);
    }

    @Operation(
            summary = "Get pet details by ID",
            description = "Public (no authentication required). Returns the PetResponse for the requested pet ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet found"),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive pet ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @SecurityRequirements()
    @GetMapping("/{id}")
    public PetResponse get(@PathVariable("id") @Positive Long id) {
        return petService.get(id);
    }

    /** FR1: staff adds a pet to a shelter listing. */
    @Operation(
            summary = "Create a new pet listing",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Creates a pet listing in AVAILABLE status and returns "
                    + "the created PetResponse with a Location header.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pet created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Shelter not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ResponseEntity<PetResponse> create(@Valid @RequestBody CreatePetRequest request) {
        PetResponse created = petService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/pets/" + created.id())).body(created);
    }

    @Operation(
            summary = "Replace editable pet listing fields",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Replaces editable pet attributes (name, breed, "
                    + "birthDate, traits, photoUrl) without altering status or owner, returning the updated PetResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet updated"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public PetResponse update(@PathVariable("id") @Positive Long id, @Valid @RequestBody UpdatePetRequest request) {
        return petService.update(id, request);
    }

    @Operation(
            summary = "Partially update editable pet listing fields",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Updates non-null fields on the pet listing without "
                    + "altering status or owner and returns the updated PetResponse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pet updated"),
            @ApiResponse(responseCode = "400", description = "Invalid pet ID or request body",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public PetResponse patch(@PathVariable("id") @Positive Long id, @Valid @RequestBody PatchPetRequest request) {
        return petService.patch(id, request);
    }

    @Operation(
            summary = "Delete a pet with no adoption or clinic history",
            description = "Allowed roles: ADMIN, SHELTER_STAFF. Deletes a pet that has no adoption applications, "
                    + "appointments, visit records, or vaccinations, returning 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pet deleted", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid or non-positive pet ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Caller role is not permitted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pet not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Pet has history and cannot be deleted",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHELTER_STAFF')")
    public ResponseEntity<Void> delete(@PathVariable("id") @Positive Long id) {
        petService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
