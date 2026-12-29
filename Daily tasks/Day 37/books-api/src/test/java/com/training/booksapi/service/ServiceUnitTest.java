package com.training.booksapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.dto.RegisterRequest;
import com.training.booksapi.dto.UserResponse;
import com.training.booksapi.entity.Book;
import com.training.booksapi.entity.Role;
import com.training.booksapi.entity.User;
import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.exception.DuplicateUsernameException;
import com.training.booksapi.repository.BookRepository;
import com.training.booksapi.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private AuthService authService;

    @InjectMocks
    private BookService bookService;

    @Test
    void registerEncodesPasswordAndAssignsUserRole() {
        when(userRepository.existsByUsername("asha")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = authService.register(new RegisterRequest(" asha ", "Secret@123"));

        assertThat(response.username()).isEqualTo("asha");
        assertThat(response.role()).isEqualTo(Role.USER);
        verify(passwordEncoder).encode("Secret@123");
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.existsByUsername("asha")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("asha", "Secret@123")))
                .isInstanceOf(DuplicateUsernameException.class);
    }

    @Test
    void getBookByIdThrowsWhenMissing() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void createBookSavesTrimmedFields() {
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.createBook(
                new BookRequest("  Effective Java ", " Joshua Bloch ", " Best practices "));

        assertThat(response.title()).isEqualTo("Effective Java");
        assertThat(response.author()).isEqualTo("Joshua Bloch");
        assertThat(response.description()).isEqualTo("Best practices");
    }
}
