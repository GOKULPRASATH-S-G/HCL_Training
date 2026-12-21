package com.training.booksapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // let @NotBlank decide whether the field is required
        }
        String isbn = value.replaceAll("[\\s-]", "");
        if (isbn.length() == 10) {
            return isValidIsbn10(isbn);
        }
        if (isbn.length() == 13) {
            return isValidIsbn13(isbn);
        }
        return false;
    }

    /** ISBN-10: nine digits and a last character that is a digit or X (meaning 10). Weighted sum must be divisible by 11. */
    private static boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char c = isbn.charAt(i);
            int digit;
            if (c == 'X' && i == 9) {
                digit = 10;
            } else if (Character.isDigit(c)) {
                digit = c - '0';
            } else {
                return false;
            }
            sum += (10 - i) * digit;
        }
        return sum % 11 == 0;
    }

    /** ISBN-13: thirteen digits. Weights alternate 1 and 3. Weighted sum must be divisible by 10. */
    private static boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char c = isbn.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            sum += (c - '0') * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }
}
