# Day 38 – JWT Authentication

## Objective

To implement JWT (JSON Web Token) authentication in a Spring Boot application using Spring Security. The application authenticates users using username and password, generates JWT access and refresh tokens, and protects API endpoints using token validation.

## Technologies Used

- Java 21
- Spring Boot 3.5.8
- Spring Security
- Spring Data JPA
- PostgreSQL
- Maven
- JJWT
- BCrypt Password Encoder
- REST API
- Postman

## Concepts Covered

### 1. JWT Structure

A JWT consists of three parts:

- **Header:** Contains the token type and signing algorithm.
- **Payload:** Contains claims such as username, role, issued time, and expiration time.
- **Signature:** Verifies the integrity and authenticity of the token.

Format:

`Header.Payload.Signature`

### 2. JWT Authentication Flow

1. User sends username and password to the login endpoint.
2. Spring Security authenticates the credentials.
3. The application generates a signed JWT access token.
4. A refresh token is also generated and stored in the database.
5. The client stores the tokens and sends the access token with protected requests.
6. The JWT filter extracts the token from the Authorization header.
7. The token signature and expiration are validated.
8. User details are loaded from the database.
9. Authentication is stored in the SecurityContext.
10. Spring Security allows or rejects the request based on authentication and authorization rules.

### 3. OncePerRequestFilter

A custom JWT authentication filter extends `OncePerRequestFilter`.

Responsibilities:
- Read the Authorization header.
- Extract the Bearer token.
- Validate the JWT.
- Extract the username.
- Load user details.
- Set authentication in SecurityContextHolder.

### 4. JWT Service

The JWT service handles:

- Generating access tokens.
- Extracting username from the token.
- Validating token signature.
- Checking token expiration.

### 5. Secret Key

The secret key is used to sign and verify JWT tokens.

- It is stored on the backend.
- It should be configured using an environment variable.
- It must not be exposed to the frontend or stored inside the JWT.
- The same signing key must be available to validate tokens after application restarts.

### 6. Access Token and Refresh Token

| Access Token | Refresh Token |
|---|---|
| Used to access protected APIs | Used to obtain a new access token |
| Short expiry (5 minutes) | Longer expiry (7 days) |
| JWT format | Random opaque token |
| Validated using signature and expiry | Validated using database record and expiry |

### 7. Token Revocation

Refresh tokens are stored in the database.

- When a refresh token is used, the old token is revoked.
- A new access token and refresh token are generated.
- During logout, the supplied refresh token is revoked.

An already-issued access token remains usable until its expiry in this implementation.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a new user |
| POST | `/auth/login` | Authenticate and generate tokens |
| POST | `/auth/refresh` | Generate a new token pair |
| POST | `/auth/logout` | Revoke refresh token |
| GET | `/api/secure` | Access protected resource |
| GET | `/api/admin/dashboard` | ADMIN-only endpoint |

## Testing Using Postman

### 1. User Registration

Endpoint: `POST /auth/register`

Sample request:

```json
{
  "username": "student1",
  "password": "Password123"
}
```

Expected result: User registered successfully.

### 2. User Login

Endpoint: `POST /auth/login`

Sample request:

```json
{
  "username": "student1",
  "password": "Password123"
}
```

Expected result:
- Access token generated.
- Refresh token generated.
- Token expiry returned.

### 3. Access Protected API

Endpoint: `GET /api/secure`

Add the request header:

`Authorization: Bearer <access_token>`

Expected result: Protected resource is accessible with a valid token.

### 4. Refresh Token

Endpoint: `POST /auth/refresh`

Sample request:

```json
{
  "refreshToken": "<refresh_token>"
}
```

Expected result: Old refresh token is revoked and a new token pair is generated.

### 5. Logout

Endpoint: `POST /auth/logout`

Sample request:

```json
{
  "refreshToken": "<refresh_token>"
}
```

Expected result: Refresh token is revoked.

## Expected Security Behaviour

- Public registration and login endpoints are accessible without an access token.
- Protected endpoints require a valid JWT.
- Expired or tampered JWT tokens are rejected.
- Invalid authentication returns HTTP 401.
- Authenticated users without the required role receive HTTP 403.
- Passwords are stored using BCrypt.
- The application uses stateless session management.

## Learning Outcomes

- Understood JWT structure and token generation.
- Learned how JWT signatures work.
- Understood the purpose of a secret key.
- Implemented JWT validation using OncePerRequestFilter.
- Learned how SecurityContextHolder stores authentication.
- Understood access tokens and refresh tokens.
- Implemented refresh-token rotation and revocation.
- Applied role-based authorization using Spring Security.

## Conclusion

Successfully implemented JWT-based authentication in a Spring Boot REST API. The application authenticates users, generates and validates JWT access tokens, supports refresh-token rotation and logout revocation, and protects API endpoints using Spring Security.
