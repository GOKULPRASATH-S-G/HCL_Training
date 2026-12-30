package com.hcl.day38.service;

import com.hcl.day38.dto.*;
import com.hcl.day38.entity.*;
import com.hcl.day38.repository.*;
import com.hcl.day38.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private final AppUserRepository userRepository;
    private final RefreshTokenRepository refreshRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final long REFRESH_LIFETIME_SECONDS = 7 * 24 * 60 * 60;

    public AuthService(AppUserRepository userRepository, RefreshTokenRepository refreshRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.refreshRepository = refreshRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        userRepository.save(new AppUser(request.username(),
                passwordEncoder.encode(request.password()), "USER"));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AppUser user = userRepository.findByUsername(request.username()).orElseThrow();
        return createTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String token) {
        RefreshToken saved = refreshRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (saved.isRevoked() || saved.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token is expired or revoked");
        }
        saved.setRevoked(true);
        return createTokens(saved.getUser());
    }

    @Transactional
    public void logout(String token) {
        RefreshToken saved = refreshRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        saved.setRevoked(true);
    }

    private AuthResponse createTokens(AppUser user) {
        String access = jwtService.generateAccessToken(user.getUsername(), user.getRole());
        byte[] randomBytes = new byte[48];
        secureRandom.nextBytes(randomBytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        refreshRepository.save(new RefreshToken(refresh, user,
                Instant.now().plusSeconds(REFRESH_LIFETIME_SECONDS)));
        return new AuthResponse("Bearer", access, refresh, jwtService.getAccessExpiryMs() / 1000);
    }
}
