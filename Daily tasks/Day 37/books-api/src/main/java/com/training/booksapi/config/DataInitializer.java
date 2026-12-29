package com.training.booksapi.config;

import com.training.booksapi.entity.Book;
import com.training.booksapi.entity.Role;
import com.training.booksapi.entity.User;
import com.training.booksapi.repository.BookRepository;
import com.training.booksapi.repository.UserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Seeds development-only sample users and books on startup when empty. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String userUsername;
    private final String userPassword;

    public DataInitializer(
            UserRepository userRepository,
            BookRepository bookRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.admin-username}") String adminUsername,
            @Value("${app.seed.admin-password}") String adminPassword,
            @Value("${app.seed.user-username}") String userUsername,
            @Value("${app.seed.user-password}") String userPassword) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.userUsername = userUsername;
        this.userPassword = userPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User(adminUsername, passwordEncoder.encode(adminPassword), Role.ADMIN),
                    new User(userUsername, passwordEncoder.encode(userPassword), Role.USER)));
        }

        if (bookRepository.count() == 0) {
            bookRepository.saveAll(List.of(
                    new Book("Java Basics Handbook", "Anita Rao", "Foundational Java 21 concepts and practice."),
                    new Book("Spring Boot in Practice", "Vikram Shah", "Building REST APIs with Spring Boot."),
                    new Book("Clean Security Patterns", "Meera Nair", "Securing APIs with Spring Security.")));
        }
    }
}
