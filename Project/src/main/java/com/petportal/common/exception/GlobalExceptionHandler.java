package com.petportal.common.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Every error leaves the API as RFC 9457 ProblemDetail (NFR-13).
 * Stack traces are logged on the server only, never returned to the client.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String PROBLEM_BASE_URI = "https://petportal.example/problems/";
    private static final String VALIDATION_FAILED_SLUG = "validation-failed";
    private static final String VALIDATION_FAILED_TITLE = "Validation failed";
    private static final String VALIDATION_FAILED_DETAIL = "One or more fields are invalid.";
    private static final String ERRORS_PROPERTY = "errors";
    private static final String FIELD_KEY = "field";
    private static final String MESSAGE_KEY = "message";
    private static final String DEFAULT_INVALID_MESSAGE = "invalid";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex) {
        return respond(buildProblem(HttpStatus.NOT_FOUND, "not-found", "Resource not found", ex.getMessage()));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRequest(InvalidRequestException ex) {
        return respond(buildProblem(HttpStatus.BAD_REQUEST, "invalid-request", "Invalid request", ex.getMessage()));
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ProblemDetail> handleBusinessRule(BusinessRuleViolationException ex) {
        return respond(buildProblem(HttpStatus.CONFLICT, "business-rule-violation", "Business rule violated", ex.getMessage()));
    }

    @ExceptionHandler(OwnershipViolationException.class)
    public ResponseEntity<ProblemDetail> handleOwnership(OwnershipViolationException ex) {
        return respond(buildProblem(HttpStatus.FORBIDDEN, "ownership-violation", "Ownership check failed", ex.getMessage()));
    }

    @ExceptionHandler(UnauthenticatedException.class)
    public ResponseEntity<ProblemDetail> handleUnauthenticated(UnauthenticatedException ex) {
        return respond(buildProblem(HttpStatus.UNAUTHORIZED, "unauthorized", "Authentication required", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleForbidden(AccessDeniedException ex) {
        return respond(buildProblem(HttpStatus.FORBIDDEN, "forbidden", "Access denied",
                "You do not have permission to perform this action."));
    }

    /** Two requests changed the same row (NFR-05): the loser gets 409 and must reload. */
    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ProblemDetail> handleConcurrentModification(RuntimeException ex) {
        log.warn("Optimistic locking conflict detected");
        return respond(buildProblem(HttpStatus.CONFLICT, "concurrent-modification", "Concurrent modification",
                "The resource was changed by another request. Reload it and try again."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Database constraint violated");
        return respond(buildProblem(HttpStatus.CONFLICT, "data-conflict", "Data conflict",
                "The request conflicts with existing data."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return respond(buildProblem(HttpStatus.BAD_REQUEST, "invalid-parameter", "Invalid parameter",
                "Invalid value for parameter '" + ex.getName() + "'."));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ProblemDetail> handleInvalidSortProperty(PropertyReferenceException ex) {
        return respond(buildProblem(HttpStatus.BAD_REQUEST, "invalid-sort", "Invalid sort parameter",
                "Unsupported sort property '" + ex.getPropertyName() + "'."));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> errors = ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        FIELD_KEY, leafFieldName(v),
                        MESSAGE_KEY, Objects.toString(v.getMessage(), DEFAULT_INVALID_MESSAGE)))
                .toList();
        return respond(validationProblem(HttpStatus.BAD_REQUEST, errors));
    }

    private String leafFieldName(ConstraintViolation<?> violation) {
        String leaf = violation.getPropertyPath().toString();
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getName() != null && !node.getName().isBlank()) {
                leaf = node.getName();
            }
        }
        return leaf;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        log.error("Unhandled error", ex);
        return respond(buildProblem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Unexpected error",
                "An unexpected error occurred."));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = buildProblem(HttpStatus.BAD_REQUEST, "malformed-json", "Malformed request body",
                "The request body could not be read.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = buildProblem(HttpStatus.METHOD_NOT_ALLOWED, "method-not-allowed",
                "Method not allowed", Objects.toString(ex.getMessage(), "Request method is not supported."));
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getAllErrors().stream()
                .map(this::toFieldError)
                .toList();
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(validationProblem(status, errors));
    }

    private ProblemDetail validationProblem(HttpStatusCode status, List<Map<String, String>> errors) {
        ProblemDetail problem = buildProblem(status, VALIDATION_FAILED_SLUG, VALIDATION_FAILED_TITLE,
                VALIDATION_FAILED_DETAIL);
        problem.setProperty(ERRORS_PROPERTY, errors);
        return problem;
    }

    private Map<String, String> toFieldError(ObjectError error) {
        String field = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
        return Map.of(FIELD_KEY, field, MESSAGE_KEY, Objects.toString(error.getDefaultMessage(), DEFAULT_INVALID_MESSAGE));
    }

    private ProblemDetail buildProblem(HttpStatusCode status, String slug, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(PROBLEM_BASE_URI + slug));
        problem.setTitle(title);
        return problem;
    }

    private ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
