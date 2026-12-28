package com.petportal.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.petportal.dto.AuthDtos.RegisterRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RegisterRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Short1, too short",
            "OnlyLetters, no digit",
            "12345678, no letter",
            "abc, too short and no digit"
    })
    void invalidPasswordsAreRejectedByJakartaValidator(String password, String reason) {
        RegisterRequest request = new RegisterRequest("asha@example.com", password, "Asha Raman", null);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertThat(violations)
                .as("Expected password validation failure (%s)", reason)
                .anyMatch(v -> v.getPropertyPath().toString().equals("password"));
    }
}
