package com.training.booksapi.controller;

import com.training.booksapi.dto.AuthorResponse;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.mapper.AuthorMapper;
import com.training.booksapi.mapper.BookMapper;
import com.training.booksapi.model.Author;
import com.training.booksapi.service.AuthorService;
import com.training.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Authors, and the nested resource of books written by an author.
 */
@Tag(name = "Authors", description = "Browse authors and the books they wrote")
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private static final String BAD_ID_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Invalid parameter\",\"status\":400,"
            + "\"detail\":\"Parameter 'id' has an invalid value\"}";
    private static final String AUTHOR_NOT_FOUND_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Author not found\",\"status\":404,"
            + "\"detail\":\"Author with id 9999 was not found\"}";
    private static final String NOT_ACCEPTABLE_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Not acceptable\",\"status\":406,"
            + "\"detail\":\"The API can only respond as application/json or application/xml\"}";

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

    @Operation(summary = "List authors",
            description = "Returns every author with the id to use in the nested /books route.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All authors"),
            @ApiResponse(responseCode = "406", description = "The Accept header asks for a format other than JSON or XML",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not acceptable", value = NOT_ACCEPTABLE_EXAMPLE)))
    })
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<AuthorResponse> list() {
        return authorService.findAll().stream()
                .map(authorMapper::toResponse)
                .toList();
    }

    @Operation(summary = "Get an author by id",
            description = "Returns one author.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The author"),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "invalid id", value = BAD_ID_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No author has this id",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = AUTHOR_NOT_FOUND_EXAMPLE)))
    })
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public AuthorResponse getById(
            @Parameter(description = "Author id", example = "1") @PathVariable Long id) {
        return authorMapper.toResponse(authorService.getById(id));
    }

    @Operation(summary = "List an author's books",
            description = "Nested resource: returns the books whose author is this author. "
                    + "An author with no books returns an empty array.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The author's books, possibly an empty array"),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "invalid id", value = BAD_ID_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No author has this id",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = AUTHOR_NOT_FOUND_EXAMPLE)))
    })
    @GetMapping(value = "/{id}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<BookResponse> booksByAuthor(
            @Parameter(description = "Author id", example = "1") @PathVariable Long id) {
        Author author = authorService.getById(id);
        return bookService.findByAuthorName(author.getName()).stream()
                .map(bookMapper::toResponse)
                .toList();
    }
}
