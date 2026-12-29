package com.training.booksapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.entity.Book;
import com.training.booksapi.entity.Role;
import com.training.booksapi.entity.User;
import com.training.booksapi.repository.BookRepository;
import com.training.booksapi.repository.UserRepository;
import com.training.booksapi.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BooksSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private BookService bookService;

    private Book seededBook;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        userRepository.deleteAll();

        userRepository.save(new User("testadmin", passwordEncoder.encode("Admin@123"), Role.ADMIN));
        userRepository.save(new User("testuser", passwordEncoder.encode("User@123"), Role.USER));
        seededBook = bookRepository.save(new Book("Clean Code", "Robert Martin", "Agile craftsmanship"));
    }

    @Test
    void registerStoresBcryptPasswordAndAssignsUserRole() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"newreader","password":"Password@123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newreader"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        User saved = userRepository.findByUsername("newreader").orElseThrow();
        assertThat(saved.getRole()).isEqualTo(Role.USER);
        assertThat(saved.getPassword()).isNotEqualTo("Password@123");
        assertThat(passwordEncoder.matches("Password@123", saved.getPassword())).isTrue();
    }

    @Test
    void registerRejectsDuplicateUsernameWith409() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testuser","password":"Password@123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void publicEndpointSucceedsWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/books/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void unauthenticatedAndInvalidCredentialsReturn401Json() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication is required to access this resource"));

        mockMvc.perform(get("/api/books")
                        .with(httpBasic("testuser", "WrongPass")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void userCanReadBooksButReceives403OnAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/books")
                        .with(httpBasic("testuser", "User@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));

        mockMvc.perform(get("/api/books/{id}", seededBook.getId())
                        .with(httpBasic("testuser", "User@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Robert Martin"));

        mockMvc.perform(post("/api/books")
                        .with(httpBasic("testuser", "User@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"New Book","author":"Author","description":"Desc"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("You do not have permission to access this resource"));
    }

    @Test
    void adminCanCreateUpdateAndDeleteBooks() throws Exception {
        String createdJson = mockMvc.perform(post("/api/books")
                        .with(httpBasic("testadmin", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Java 21 Guide","author":"Anita Rao","description":"Modern Java"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java 21 Guide"))
                .andReturn().getResponse().getContentAsString();

        long createdId = objectMapper.readTree(createdJson).get("id").asLong();

        mockMvc.perform(put("/api/books/{id}", createdId)
                        .with(httpBasic("testadmin", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Java 21 Second Ed","author":"Anita Rao","description":"Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java 21 Second Ed"));

        mockMvc.perform(delete("/api/books/{id}", createdId)
                        .with(httpBasic("testadmin", "Admin@123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/{id}", createdId)
                        .with(httpBasic("testadmin", "Admin@123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void methodLevelPreAuthorizeBlocksNonAdminCreateBookCall() {
        assertThatThrownBy(() -> bookService.createBook(new BookRequest("Blocked", "Author", "Desc")))
                .isInstanceOf(AccessDeniedException.class);
    }
}
