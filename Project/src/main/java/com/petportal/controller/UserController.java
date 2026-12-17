package com.petportal.controller;

import com.petportal.dto.UserDtos.CreateUserRequest;
import com.petportal.dto.UserDtos.PatchUserRequest;
import com.petportal.dto.UserDtos.UpdateUserRequest;
import com.petportal.dto.UserDtos.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import com.petportal.common.web.AllowedRoles;
import com.petportal.model.Role;
import com.petportal.service.UserService;

@Tag(name = "Users", description = "Endpoints for managing Pet Portal users (Admin, Shelter Staff, Veterinarian, Adopter)")
@RestController
@RequestMapping("/api/v1/users")
@AllowedRoles(Role.ADMIN)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "List users with pagination and optional role filter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of matching users"),
            @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameter")
    })
    @GetMapping
    public Page<UserResponse> list(
            @RequestParam(name = "role", required = false) Role role,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return userService.search(role, pageable);
    }

    @Operation(summary = "Get user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable("id") Long id) {
        return userService.get(id);
    }

    @Operation(summary = "Create a new user")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation error"),
            @ApiResponse(responseCode = "404", description = "Vet or shelter not found"),
            @ApiResponse(responseCode = "409", description = "User email already exists")
    })
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse created = userService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/users/" + created.id())).body(created);
    }

    @Operation(summary = "Update user profile and role (idempotent PUT)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID or request body"),
            @ApiResponse(responseCode = "404", description = "User, vet, or shelter not found"),
            @ApiResponse(responseCode = "409", description = "User email already exists")
    })
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable("id") Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @Operation(summary = "Partially update selected user fields (PATCH)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID or request body"),
            @ApiResponse(responseCode = "404", description = "User, vet, or shelter not found"),
            @ApiResponse(responseCode = "409", description = "User email already exists")
    })
    @PatchMapping("/{id}")
    public UserResponse patch(@PathVariable("id") Long id, @Valid @RequestBody PatchUserRequest request) {
        return userService.patch(id, request);
    }

    @Operation(summary = "Delete user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
