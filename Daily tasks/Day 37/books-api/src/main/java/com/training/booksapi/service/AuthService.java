package com.training.booksapi.service;

import com.training.booksapi.dto.RegisterRequest;
import com.training.booksapi.dto.UserResponse;
import com.training.booksapi.entity.Role;
import com.training.booksapi.entity.User;
import com.training.booksapi.exception.DuplicateUsernameException;
import com.training.booksapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedUsername = request.username().trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateUsernameException(normalizedUsername);
        }

        // Encode the raw password with BCrypt and always assign USER role for public registration.
        String encodedPassword = passwordEncoder.encode(request.password());
        User saved = userRepository.save(new User(normalizedUsername, encodedPassword, Role.USER));
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole());
    }
}
