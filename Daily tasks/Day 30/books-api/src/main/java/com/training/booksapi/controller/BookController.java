package com.training.booksapi.controller;

import com.training.booksapi.dto.BookPatchRequest;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.mapper.BookMapper;
import com.training.booksapi.model.Book;
import com.training.booksapi.service.AuthorService;
import com.training.booksapi.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for books. Responses are JSON or XML, chosen by the Accept header (JSON by default).
 *
 *   GET    /api/v1/books            search (?title= &author= &year=)   -> 200 | 406
 *   GET    /api/v1/books/{id}       one book                            -> 200 | 404 | 406
 *   POST   /api/v1/books            create                              -> 201 + Location
 *   PUT    /api/v1/books/{id}       full replace                        -> 200 | 404
 *   PATCH  /api/v1/books/{id}       partial update (only sent fields)   -> 200 | 404
 *   DELETE /api/v1/books/{id}       delete                              -> 204 | 404
 */
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private static final String[] RESPONSE_TYPES = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE };

    private final BookService bookService;
    private final AuthorService authorService;
    private final BookMapper bookMapper;

    public BookController(BookService bookService, AuthorService authorService, BookMapper bookMapper) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.bookMapper = bookMapper;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<BookResponse> search(@RequestParam(required = false) String title,
                                     @RequestParam(required = false) String author,
                                     @RequestParam(required = false) Integer year) {
        return bookService.findAll(title, author, year).stream()
                .map(bookMapper::toResponse)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse getById(@PathVariable Long id) {
        return bookMapper.toResponse(bookService.getById(id));
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        authorService.ensureExists(request.author());
        Book saved = bookService.create(bookMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(bookMapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        authorService.ensureExists(request.author());
        Book updated = bookService.update(id, bookMapper.toEntity(request));
        return bookMapper.toResponse(updated);
    }

    @PatchMapping("/{id}")
    public BookResponse patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        Book existing = bookService.getById(id);
        authorService.ensureExists(request.author());
        Book updated = bookService.update(id, bookMapper.applyPatch(existing, request));
        return bookMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
