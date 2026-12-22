package com.training.booksapi.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import com.training.booksapi.exception.BookAlreadyBorrowedException;
import com.training.booksapi.exception.InvalidSortException;
import com.training.booksapi.exception.LoanLimitExceededException;
import com.training.booksapi.exception.LoanNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * One place that turns every error into a ProblemDetail (RFC 7807) response.
 *
 * Every response here is written as application/problem+json, whatever the Accept header says.
 * That way an error never turns into a second error (for example a 406 while reporting a 400).
 *
 * Failures that the client caused are 4xx. A 500 is reserved for real bugs in the server.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final MediaType PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON;

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBookNotFound(BookNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Book not found", ex.getMessage());
    }

    @ExceptionHandler(AuthorNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleAuthorNotFound(AuthorNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Author not found", ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResource() {
        return problem(HttpStatus.NOT_FOUND, "Endpoint not found", "No endpoint matches this URL");
    }

    /** @Valid failed: list every invalid field so the client can fix them all in one go. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, Object>> errors = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("field", fieldError.getField());
            error.put("message", fieldError.getDefaultMessage());
            error.put("rejectedValue", fieldError.getRejectedValue());
            errors.add(error);
        }
        ProblemDetail detail = build(HttpStatus.BAD_REQUEST, "Validation failed",
                "One or more fields are invalid");
        detail.setProperty("errors", errors);
        return respond(HttpStatus.BAD_REQUEST, detail);
    }

    /** Body is missing, is not valid JSON or XML, or does not match the expected shape. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleUnreadableBody() {
        return problem(HttpStatus.BAD_REQUEST, "Malformed request body",
                "The request body is missing or cannot be read as JSON or XML");
    }

    /** e.g. /api/v1/books?year=abc, or /api/v1/books/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid parameter",
                "Parameter '" + ex.getName() + "' has an invalid value");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        ProblemDetail detail = build(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", ex.getMessage());
        String allowed = ex.getSupportedHttpMethods() == null ? "" : ex.getSupportedHttpMethods().stream()
                .map(HttpMethod::name)
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .header(HttpHeaders.ALLOW, allowed)
                .contentType(PROBLEM_JSON)
                .body(detail);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleUnsupportedContentType() {
        return problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type",
                "Send the body as application/json or application/xml");
    }

    /** Accept header asks for a format the API cannot produce (e.g. text/csv). */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ProblemDetail> handleNotAcceptable() {
        return problem(HttpStatus.NOT_ACCEPTABLE, "Not acceptable",
                "The API can only respond as application/json or application/xml");
    }

    /** A unique constraint was broken, for example the same ISBN saved twice. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleConflict() {
        return problem(HttpStatus.CONFLICT, "Conflict",
                "The data conflicts with an existing record, for example an ISBN that is already stored");
    }

    @ExceptionHandler(BookAlreadyBorrowedException.class)
    public ResponseEntity<ProblemDetail> handleAlreadyBorrowed(BookAlreadyBorrowedException ex) {
        return problem(HttpStatus.CONFLICT, "Book already borrowed", ex.getMessage());
    }

    @ExceptionHandler(LoanLimitExceededException.class)
    public ResponseEntity<ProblemDetail> handleLoanLimit(LoanLimitExceededException ex) {
        return problem(HttpStatus.CONFLICT, "Loan limit reached", ex.getMessage());
    }

    @ExceptionHandler(LoanNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleLoanNotFound(LoanNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Loan not found", ex.getMessage());
    }

    @ExceptionHandler(InvalidSortException.class)
    public ResponseEntity<ProblemDetail> handleInvalidSort(InvalidSortException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid sort", ex.getMessage());
    }

    /** Two requests changed the same row at the same time. The @Version check rejected the second one. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimisticLock() {
        return problem(HttpStatus.CONFLICT, "Conflict",
                "This record was changed by someone else. Reload it and try again.");
    }

    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleMemberNotFound(MemberNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Member not found", ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        return respond(status, build(status, title, detail));
    }

    private ProblemDetail build(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }

    private ResponseEntity<ProblemDetail> respond(HttpStatus status, ProblemDetail body) {
        return ResponseEntity.status(status).contentType(PROBLEM_JSON).body(body);
    }
}
