package com.petportal.service;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.common.exception.UnauthenticatedException;
import com.petportal.config.JwtProperties;
import com.petportal.dto.AuthDtos.LoginRequest;
import com.petportal.dto.AuthDtos.LogoutRequest;
import com.petportal.dto.AuthDtos.RefreshRequest;
import com.petportal.dto.AuthDtos.RegisterRequest;
import com.petportal.dto.AuthDtos.TokenResponse;
import com.petportal.dto.AuthDtos.UserResponse;
import com.petportal.model.AppUser;
import com.petportal.model.Owner;
import com.petportal.model.RefreshToken;
import com.petportal.model.Role;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.OwnerRepository;
import com.petportal.repository.RefreshTokenRepository;
import com.petportal.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration, login, refresh rotation, logout, and profile lookup. */
@Service
public class AuthService {

    private static final int REFRESH_TOKEN_BYTES = 32;
    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AppUserRepository appUserRepository;
    private final OwnerRepository ownerRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final Clock clock;
    private final String dummyHash;

    public AuthService(
            AppUserRepository appUserRepository,
            OwnerRepository ownerRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            Clock clock) {
        this.appUserRepository = appUserRepository;
        this.ownerRepository = ownerRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("timing-protection-dummy-secret");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (appUserRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleViolationException("An account with email '" + email + "' already exists.");
        }

        String phone = request.phone() == null || request.phone().isBlank() ? null : request.phone().trim();
        String passwordHash = passwordEncoder.encode(request.password());
        AppUser savedUser = appUserRepository.save(
                new AppUser(email, passwordHash, request.fullName().trim(), phone, Role.ADOPTER));

        ownerRepository.findByEmailIgnoreCase(email)
                .ifPresentOrElse(
                        existing -> {
                            existing.setUser(savedUser);
                            ownerRepository.save(existing);
                        },
                        () -> ownerRepository.save(
                                new Owner(savedUser.getFullName(), savedUser.getEmail(), savedUser.getPhone(), savedUser)));

        return toUserResponse(savedUser);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        Optional<AppUser> candidate = appUserRepository.findByEmailIgnoreCase(email);
        String targetHash = candidate.map(AppUser::getPasswordHash).orElse(dummyHash);

        // Always verify against a BCrypt hash so unknown emails do not expose timing differences.
        boolean passwordValid = passwordEncoder.matches(request.password(), targetHash);
        if (candidate.isEmpty() || !passwordValid || !candidate.get().isEnabled()) {
            throw new UnauthenticatedException("Invalid email or password");
        }

        return issueTokenPair(candidate.get(), clock.instant());
    }

    @Transactional(noRollbackFor = UnauthenticatedException.class)
    public TokenResponse refresh(RefreshRequest request) {
        String hash = sha256Hex(request.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthenticatedException("Invalid refresh token."));

        if (existing.isRevoked()) {
            refreshTokenRepository.revokeAllActiveByUserId(existing.getUser().getId());
            throw new UnauthenticatedException("Refresh token has been revoked.");
        }

        Instant now = clock.instant();
        if (!existing.isActive(now) || !existing.getUser().isEnabled()) {
            throw new UnauthenticatedException("Refresh token has expired.");
        }

        existing.revoke();
        return issueTokenPair(existing.getUser(), now);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String hash = sha256Hex(request.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(RefreshToken::revoke);
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return toUserResponse(user);
    }

    private TokenResponse issueTokenPair(AppUser user, Instant now) {
        String accessToken = jwtService.generateAccessToken(user);
        byte[] randomBytes = new byte[REFRESH_TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        refreshTokenRepository.save(new RefreshToken(
                user, sha256Hex(rawRefreshToken), now.plus(jwtProperties.refreshTokenTtl())));
        return new TokenResponse(
                accessToken, rawRefreshToken, TOKEN_TYPE_BEARER, jwtService.accessTokenTtlSeconds());
    }

    private static String sha256Hex(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance(HASH_ALGORITHM)
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    private static String normalizeEmail(String rawEmail) {
        return rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    private static UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }
}
