package com.training.booksapi.controller;

import com.training.booksapi.dto.AuthorResponse;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.mapper.AuthorMapper;
import com.training.booksapi.mapper.BookMapper;
import com.training.booksapi.model.Author;
import com.training.booksapi.service.AuthorService;
import com.training.booksapi.service.BookService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Authors, and the nested resource of books written by an author.
 *
 *   GET /api/v1/authors                 list authors              -> 200
 *   GET /api/v1/authors/{id}            one author                -> 200 | 404
 *   GET /api/v1/authors/{id}/books      books by that author      -> 200 | 404
 */
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final AuthorService authorService;
    private final BookService bookService;
    private final AuthorMapper authorMapper;
    private final BookMapper bookMapper;

    public AuthorController(AuthorService authorService, BookService bookService,
                            AuthorMapper authorMapper, BookMapper bookMapper) {
        this.authorService = authorService;
        this.bookService = bookService;
        this.authorMapper = authorMapper;
        this.bookMapper = bookMapper;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<AuthorResponse> list() {
        return authorService.findAll().stream()
                .map(authorMapper::toResponse)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public AuthorResponse getById(@PathVariable Long id) {
        return authorMapper.toResponse(authorService.getById(id));
    }

    /** Nested resource: the books of one author. The author must exist, otherwise 404. */
    @GetMapping(value = "/{id}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<BookResponse> booksByAuthor(@PathVariable Long id) {
        Author author = authorService.getById(id);
        return bookService.findByAuthorName(author.getName()).stream()
                .map(bookMapper::toResponse)
                .toList();
    }
}
