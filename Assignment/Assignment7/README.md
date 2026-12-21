This assignment focuses on implementing authentication and authorization in a Spring Boot application using Spring Security and JSON Web Tokens (JWT).

The application demonstrates token-based authentication, protected REST API endpoints, role-based authorization, and security configuration.

## Technologies Used

- Java 21
- Spring Boot 3.3.5
- Spring Security
- JWT (JSON Web Token)
- Maven
- REST API
- PostgreSQL
- Spring Data JPA
- Swagger UI / OpenAPI

## Implementation

### 1. Token-Based Authentication Flow

- Implemented a login-to-protected-request authentication flow.
- Authenticate users using their credentials.
- Generate a JWT after successful authentication.
- Use the generated token to access protected endpoints.
- Validate the token before allowing access to protected resources.

### 2. Public and Protected Endpoints

- Configured one public endpoint that can be accessed without authentication.
- Configured at least two protected endpoints that require a valid JWT.
- Restricted protected resources based on authentication and authorization rules.

### 3. Role-Based Authorization

- Implemented role-based access control for two roles:
  - ADMIN
  - STUDENT
- Configured endpoint access according to user roles.
- Ensured users can access only the resources permitted by their roles.

### 4. JWT Security Concepts

Studied and explained the following concepts:

- **Token Expiry:** Defines how long a JWT remains valid.
- **Signature Validation:** Verifies that a token has not been modified and was signed using the expected key.
- **Refresh Token Risks:** Explains the security risks associated with refresh-token theft, misuse, and improper storage.

### 5. Security Configuration Review

Reviewed a sample Spring Security configuration and identified possible security weaknesses and missing controls.

The review covers:
- Weak authentication configuration.
- Missing authorization rules.
- Improper password handling.
- Insufficient token validation.
- Insecure secret management.
- Missing or inadequate token expiry controls.

## Testing and Verification

- Tested the public endpoint without authentication.
- Tested protected endpoints with valid JWT tokens.
- Verified access restrictions for different user roles.
- Tested requests with missing or invalid tokens.
- Reviewed token expiry and signature validation behavior.
- Examined security configuration weaknesses.

## Conclusion

This assignment focuses on understanding and implementing secure REST API access using Spring Security and JWT. It demonstrates authentication, role-based authorization, token validation, and security configuration review.