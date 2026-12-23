package com.petportal.shelter.controller;

import com.petportal.shelter.dto.ShelterRequest;
import com.petportal.shelter.dto.ShelterResponse;
import com.petportal.shelter.service.ShelterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/shelters")
@Tag(name = "Shelters", description = "Shelter management APIs")
public class ShelterController {

    private final ShelterService service;

    public ShelterController(ShelterService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Register a shelter")
    public ResponseEntity<ShelterResponse> create(@Valid @RequestBody ShelterRequest request) {
        ShelterResponse response = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a shelter by ID")
    public ResponseEntity<ShelterResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    @Operation(summary = "List shelters with pagination, sorting and optional city filter")
    public ResponseEntity<Page<ShelterResponse>> getAll(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(service.getAll(city, page, size, sortBy, direction));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a shelter")
    public ResponseEntity<ShelterResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ShelterRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a shelter")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
