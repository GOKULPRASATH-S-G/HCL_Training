package com.training.booksapi.controller;

import com.training.booksapi.dto.BookPatchRequest;
import com.training.booksapi.dto.BookRequest;
import com.training.booksapi.dto.BookResponse;
import com.training.booksapi.dto.PageResponse;
import com.training.booksapi.mapper.BookMapper;
import com.training.booksapi.model.Book;
import com.training.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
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

/**
 * REST endpoints for books. Responses are JSON or XML, chosen by the Accept header (JSON by default).
 */
@Tag(name = "Books", description = "Create, read, search, update and delete books")
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private static final String BOOK_BODY_EXAMPLE =
            "{\"title\":\"Refactoring\",\"author\":\"Martin Fowler\",\"isbn\":\"9780134757599\",\"year\":2018}";
    private static final String PATCH_BODY_EXAMPLE = "{\"year\":2024}";
    private static final String VALIDATION_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Validation failed\",\"status\":400,"
            + "\"detail\":\"One or more fields are invalid\","
            + "\"errors\":[{\"field\":\"isbn\",\"message\":\"must be a valid ISBN-10 or ISBN-13\",\"rejectedValue\":\"9780134757590\"}]}";
    private static final String BAD_PARAMETER_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Invalid parameter\",\"status\":400,"
            + "\"detail\":\"Parameter 'year' has an invalid value\"}";
    private static final String BAD_SORT_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Invalid sort\",\"status\":400,"
            + "\"detail\":\"Cannot sort by 'password'. Allowed: author.name, id, title, year\"}";
    private static final String NOT_FOUND_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Book not found\",\"status\":404,"
            + "\"detail\":\"Book with id 9999 was not found\"}";
    private static final String NOT_ACCEPTABLE_EXAMPLE =
            "{\"type\":\"about:blank\",\"title\":\"Not acceptable\",\"status\":406,"
            + "\"detail\":\"The API can only respond as application/json or application/xml\"}";

    private final BookService bookService;
    private final BookMapper bookMapper;

    public BookController(BookService bookService, BookMapper bookMapper) {
        this.bookService = bookService;
        this.bookMapper = bookMapper;
    }

    @Operation(summary = "Search and page through books",
            description = "Returns one page of books, filtered and sorted. Filters combine with AND. "
                    + "Title and author match case-insensitively as part of the text. "
                    + "Use page (from 0), size (max 100) and sort, for example sort=title,asc or sort=author.name,desc. "
                    + "Sortable fields: id, title, year, author.name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "One page of matching books, possibly empty"),
            @ApiResponse(responseCode = "400", description = "A parameter has the wrong type, or the sort field is not allowed",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = {@ExampleObject(name = "invalid parameter", value = BAD_PARAMETER_EXAMPLE),
                                    @ExampleObject(name = "invalid sort", value = BAD_SORT_EXAMPLE)})),
            @ApiResponse(responseCode = "406", description = "The Accept header asks for a format other than JSON or XML",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not acceptable", value = NOT_ACCEPTABLE_EXAMPLE)))
    })
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public PageResponse<BookResponse> search(
            @Parameter(description = "Part of the title, ignoring case", example = "effective")
            @RequestParam(required = false) String title,
            @Parameter(description = "Part of the author name, ignoring case", example = "bloch")
            @RequestParam(required = false) String author,
            @Parameter(description = "Exact publication year", example = "2018")
            @RequestParam(required = false) Integer year,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        Page<BookResponse> page = bookService.search(title, author, year, pageable).map(bookMapper::toResponse);
        return PageResponse.of(page);
    }

    @Operation(summary = "Get a book by id",
            description = "Returns one book. Use the id from the list or from a create response.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The book"),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "invalid id", value = BAD_PARAMETER_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No book has this id",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = NOT_FOUND_EXAMPLE))),
            @ApiResponse(responseCode = "406", description = "The Accept header asks for a format other than JSON or XML",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not acceptable", value = NOT_ACCEPTABLE_EXAMPLE)))
    })
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public BookResponse getById(@Parameter(description = "Book id", example = "1") @PathVariable Long id) {
        return bookMapper.toResponse(bookService.getById(id));
    }

    @Operation(summary = "Create a book",
            description = "Creates a book and returns it with its new id. The author is created if the name is new. "
                    + "The Location header gives the URL of the new book.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The book to create. All fields are required.",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "Refactoring", value = BOOK_BODY_EXAMPLE))))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created. The Location header holds the URL of the new book."),
            @ApiResponse(responseCode = "400", description = "A field is missing or invalid",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "validation failed", value = VALIDATION_EXAMPLE))),
            @ApiResponse(responseCode = "409", description = "The ISBN is already stored",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "415", description = "The body is not sent as application/json or application/xml")
    })
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        Book saved = bookService.create(bookMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(bookMapper.toResponse(saved));
    }

    @Operation(summary = "Replace a book",
            description = "Replaces every field of an existing book. The id stays the same. "
                    + "PUT sends the whole book, so a field left out is invalid. Use PATCH to change only some fields.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The complete book. All fields are required.",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "Replacement", value = BOOK_BODY_EXAMPLE))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The replaced book"),
            @ApiResponse(responseCode = "400", description = "A field is missing or invalid",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "validation failed", value = VALIDATION_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No book has this id. PUT never creates a book.",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = NOT_FOUND_EXAMPLE))),
            @ApiResponse(responseCode = "409", description = "The ISBN belongs to another book, or the book was changed by someone else",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public BookResponse update(@Parameter(description = "Book id", example = "1") @PathVariable Long id,
                               @Valid @RequestBody BookRequest request) {
        return bookMapper.toResponse(bookService.update(id, bookMapper.toEntity(request)));
    }

    @Operation(summary = "Update some fields of a book",
            description = "Partial update. Only the fields you send change; the rest keep their values. An empty body {} changes nothing.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The fields to change. All fields are optional.",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "Change the year", value = PATCH_BODY_EXAMPLE))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The updated book"),
            @ApiResponse(responseCode = "400", description = "A field that was sent is invalid, for example a blank title",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "validation failed", value = VALIDATION_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No book has this id",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = NOT_FOUND_EXAMPLE))),
            @ApiResponse(responseCode = "409", description = "The ISBN belongs to another book, or the book was changed by someone else",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}")
    public BookResponse patch(@Parameter(description = "Book id", example = "1") @PathVariable Long id,
                              @Valid @RequestBody BookPatchRequest request) {
        Book existing = bookService.getById(id);
        Book merged = bookMapper.applyPatch(existing, request);
        return bookMapper.toResponse(bookService.update(id, merged));
    }

    @Operation(summary = "Delete a book",
            description = "Deletes a book permanently. A book that still has a loan cannot be deleted (409).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted. The response body is empty."),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "invalid id", value = BAD_PARAMETER_EXAMPLE))),
            @ApiResponse(responseCode = "404", description = "No book has this id",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "not found", value = NOT_FOUND_EXAMPLE))),
            @ApiResponse(responseCode = "409", description = "The book still has a loan",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Book id", example = "1") @PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
