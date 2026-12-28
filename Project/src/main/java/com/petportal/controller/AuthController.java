package com.petportal.controller;

import com.petportal.dto.AuthDtos.LoginRequest;
import com.petportal.dto.AuthDtos.LogoutRequest;
import com.petportal.dto.AuthDtos.RefreshRequest;
import com.petportal.dto.AuthDtos.RegisterRequest;
import com.petportal.dto.AuthDtos.TokenResponse;
import com.petportal.dto.AuthDtos.UserResponse;
import com.petportal.security.AuthenticatedUser;
import com.petportal.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Public registration, JWT login, refresh token rotation, logout, and caller profile")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

        private final AuthService authService;

        public AuthController(AuthService authService) {
                this.authService = authService;
        }

        @Operation(summary = "Register a new adopter account", description = "Public (no authentication required). Creates an ADOPTER account with a linked owner profile "
                        + "and returns the created UserResponse with a Location header pointing to /api/v1/auth/me.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "New adopter registration", value = """
                                        {
                                          "email": "meera.nair@example.com",
                                          "password": "StrongPass1",
                                          "fullName": "Meera Nair",
                                          "phone": "+91 98765 43210"
                                        }
                                        """))))
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Account registered"),
                        @ApiResponse(responseCode = "400", description = "Invalid request body or password rule failure", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "409", description = "Email already registered", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
        })
        @SecurityRequirements()
        @PostMapping("/register")
        public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
                UserResponse created = authService.register(request);
                return ResponseEntity.created(URI.create("/api/v1/auth/me")).body(created);
        }

        @Operation(summary = "Log in and receive JWT access and refresh tokens", description = "Public (no authentication required). Validates email and password and returns a JWT access "
                        + "token plus an opaque refresh token.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject(name = "Login credentials", value = """
                                        {
                                          "email": "admin@petportal.local",
                                          "password": "SecretPass1"
                                        }
                                        """))))
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Authenticated token pair returned"),
                        @ApiResponse(responseCode = "400", description = "Malformed or invalid request body", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "401", description = "Invalid email or password, or disabled account", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
        })
        @SecurityRequirements()
        @PostMapping("/login")
        public TokenResponse login(@Valid @RequestBody LoginRequest request) {
                return authService.login(request);
        }

        @Operation(summary = "Rotate a refresh token for a new token pair", description = "Public (no authentication required). Exchanges an active opaque refresh token for a new "
                        + "JWT access token and rotated refresh token; reusing a revoked token revokes all active tokens.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Rotated token pair returned"),
                        @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "401", description = "Invalid, expired, or revoked refresh token", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
        })
        @SecurityRequirements()
        @PostMapping("/refresh")
        public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
                return authService.refresh(request);
        }

        @Operation(summary = "Revoke a refresh token", description = "Allowed roles: any authenticated user (ADMIN, SHELTER_STAFF, VETERINARIAN, ADOPTER). "
                        + "Revokes the presented refresh token and returns 204 No Content.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Refresh token revoked", content = @Content),
                        @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid access token", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
        })
        @PostMapping("/logout")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
                authService.logout(request);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Get the currently authenticated user's profile", description = "Allowed roles: any authenticated user (ADMIN, SHELTER_STAFF, VETERINARIAN, ADOPTER). "
                        + "Returns the caller's UserResponse without exposing credential hashes.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User profile returned"),
                        @ApiResponse(responseCode = "401", description = "Missing or invalid access token", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
        })
        @GetMapping("/me")
        @PreAuthorize("isAuthenticated()")
        public UserResponse me(@AuthenticationPrincipal AuthenticatedUser caller) {
                return authService.me(caller.id());
        }
}
