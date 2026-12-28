package com.petportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.UnauthenticatedException;
import com.petportal.config.JwtProperties;
import com.petportal.dto.AuthDtos.LoginRequest;
import com.petportal.dto.AuthDtos.RefreshRequest;
import com.petportal.dto.AuthDtos.RegisterRequest;
import com.petportal.dto.AuthDtos.UserResponse;
import com.petportal.model.AppUser;
import com.petportal.model.Owner;
import com.petportal.model.RefreshToken;
import com.petportal.model.Role;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.RefreshTokenRepository;
import com.petportal.security.JwtService;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    private PasswordEncoder passwordEncoder;
    private JwtProperties jwtProperties;
    private Clock fixedClock;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        jwtProperties = new JwtProperties(
                "unit-test-secret-key-at-least-32-characters-long",
                Duration.ofMinutes(15),
                Duration.ofDays(7));
        fixedClock = Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
        authService = new AuthService(
                appUserRepository,
                ownerRepository,
                refreshTokenRepository,
                passwordEncoder,
                jwtService,
                jwtProperties,
                fixedClock);
    }

    @Nested
    class Registration {

        @Test
        void registerStoresBcryptPasswordHashNotPlainText() {
            RegisterRequest request = new RegisterRequest(
                    "neha@example.com", "SecretPass1", "Neha Verma", "+91 98765 43210");
            when(appUserRepository.existsByEmailIgnoreCase("neha@example.com")).thenReturn(false);
            when(appUserRepository.save(any(AppUser.class))).thenAnswer(inv -> {
                AppUser user = inv.getArgument(0);
                ReflectionTestUtils.setField(user, "id", 15L);
                return user;
            });
            when(ownerRepository.findByEmailIgnoreCase("neha@example.com")).thenReturn(Optional.empty());
            when(ownerRepository.save(any(Owner.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse response = authService.register(request);

            ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
            verify(appUserRepository).save(userCaptor.capture());
            AppUser savedUser = userCaptor.getValue();
            assertThat(savedUser.getPasswordHash()).isNotEqualTo("SecretPass1").startsWith("$2");
            assertThat(passwordEncoder.matches("SecretPass1", savedUser.getPasswordHash())).isTrue();
            assertThat(response.role()).isEqualTo(Role.ADOPTER);
        }

        @Test
        void registerWithDuplicateEmailThrowsConflict() {
            RegisterRequest request = new RegisterRequest("dup@example.com", "SecretPass1", "Dup User", null);
            when(appUserRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(BusinessRuleViolationException.class);
            verify(appUserRepository, never()).save(any());
        }
    }

    @Nested
    class LoginAndRefresh {

        @Test
        void loginWithWrongPasswordThrowsUnauthenticatedAndIssuesNoToken() {
            AppUser user = new AppUser(
                    "asha@example.com", passwordEncoder.encode("CorrectPass1"), "Asha", null, Role.ADOPTER);
            ReflectionTestUtils.setField(user, "id", 21L);
            when(appUserRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> authService.login(new LoginRequest("asha@example.com", "WrongPass9")))
                    .isInstanceOf(UnauthenticatedException.class)
                    .hasMessage("Invalid email or password");

            verify(jwtService, never()).generateAccessToken(any(AppUser.class));
            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        void refreshWithRevokedTokenRevokesAllUserTokensAndThrows() {
            AppUser user = new AppUser(
                    "asha@example.com", passwordEncoder.encode("CorrectPass1"), "Asha", null, Role.ADOPTER);
            ReflectionTestUtils.setField(user, "id", 42L);
            RefreshToken revoked = new RefreshToken(user, "some-hash", fixedClock.instant().plus(3, ChronoUnit.DAYS));
            revoked.revoke();

            when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(revoked));

            assertThatThrownBy(() -> authService.refresh(new RefreshRequest("reused-raw-token")))
                    .isInstanceOf(UnauthenticatedException.class);

            verify(refreshTokenRepository).revokeAllActiveByUserId(42L);
            verify(jwtService, never()).generateAccessToken(any(AppUser.class));
        }
    }
}
