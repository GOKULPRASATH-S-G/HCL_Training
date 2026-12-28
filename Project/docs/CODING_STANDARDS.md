# Pet Portal Coding Standards

## 1. Layered Architecture
- **Controller (`com.petportal.controller`)**: HTTP routing, OpenAPI documentation, `@PreAuthorize` role enforcement, `@Validated` / `@Valid` request validation, and mapping responses to HTTP status codes. Controllers never inject repositories directly.
- **Service (`com.petportal.service`)**: Transactional boundaries (`@Transactional` on writes, `@Transactional(readOnly = true)` on reads), business rules, ownership checks, sort-whitelist enforcement (`PaginationSupport`), and DTO mapping.
- **Repository (`com.petportal.repository`)**: Spring Data JPA interfaces and focused JPQL queries; never depend on controllers or services (enforced by `LayerRulesTest`).
- **Model (`com.petportal.model`)**: JPA entities, value enums, and state-transition invariants.
- **DTO (`com.petportal.dto`)**: Immutable Java records with Bean Validation and OpenAPI `@Schema` metadata. Entities and credential hashes are never exposed in responses.
- **Security & Config (`com.petportal.security`, `com.petportal.config`, `com.petportal.common`)**: Stateless Bearer JWT filter, `SecurityConfig`, `JwtProperties`, centralized `GlobalExceptionHandler`, and `CorrelationIdFilter`.

## 2. Naming & Code Hygiene
- **Classes & Records**: `PascalCase` (e.g., `AdoptionService`, `PageResponse`).
- **Methods & Fields**: `camelCase`; avoid abbreviations in public names except `id`.
- **Constants**: `UPPER_SNAKE_CASE` (`public static final` / `private static final`) for repeated literals, validation limits, page defaults, and security strengths.
- **Packages**: Lowercase singular layer names under `com.petportal`.
- **Methods & Exceptions**: Keep methods short and cohesive (target <= 30 lines); extract private helpers for distinct workflow steps. Never swallow exceptions with empty `catch` blocks, never catch `Exception` outside `GlobalExceptionHandler`, and never call `System.out` or `printStackTrace`. Remove unused imports, parameters, and dead code before merging.

## 3. Exception-to-HTTP-Status Mapping
All MVC errors are returned exclusively by `GlobalExceptionHandler` as RFC 9457 `ProblemDetail` (`application/problem+json`), never exposing stack traces, SQL queries, or database constraint names (pre-MVC authentication/authorization errors use `SecurityConfig` `ProblemDetail` handlers):

| Exception | HTTP Status | Problem Type Slug |
|---|---|---|
| `MethodArgumentNotValidException`, `ConstraintViolationException`, `MethodArgumentTypeMismatchException`, `HttpMessageNotReadableException`, `InvalidRequestException`, `PropertyReferenceException` | `400 Bad Request` | `validation-failed`, `invalid-parameter`, `malformed-json`, `invalid-request`, `invalid-sort` |
| `UnauthenticatedException`, Spring Security entry point | `401 Unauthorized` | `unauthorized` |
| `OwnershipViolationException`, `AccessDeniedException` | `403 Forbidden` | `ownership-violation`, `forbidden` |
| `ResourceNotFoundException` | `404 Not Found` | `not-found` |
| `HttpRequestMethodNotSupportedException` | `405 Method Not Allowed` | `method-not-allowed` |
| `BusinessRuleViolationException`, `OptimisticLockingFailureException`, `OptimisticLockException`, `DataIntegrityViolationException` | `409 Conflict` | `business-rule-violation`, `concurrent-modification`, `data-conflict` |
| Any unhandled `Exception` | `500 Internal Server Error` | `internal-error` |

## 4. Logging Rules (SLF4J Only)
- Use SLF4J (`LoggerFactory.getLogger(...)`); keep `%X{correlationId:-}` in the `application.yml` pattern alongside `CorrelationIdFilter` (`X-Correlation-Id`).
- Log **IDs and event names only** (e.g., `Application {} approved for pet {}`, `userId={}, role={}`).
- **Never log PII or secrets**: no raw passwords, password hashes, access/refresh tokens, token hashes, emails, phone numbers, full names, or home descriptions.
