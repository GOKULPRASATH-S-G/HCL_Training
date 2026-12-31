# Day 39 – AI Integration (Security)

## Hands-on Task: Flaw Hunt

### Objective

The objective of this task is to review AI-generated Spring Security configurations, identify security vulnerabilities, understand their impact, and suggest appropriate corrections.

## Technologies and Tools Used

- Java
- Spring Boot
- Spring Security
- JWT
- ChatGPT (AI-assisted code review)
- Antigravity IDE

## Hands-on Activities

### 1. Review Security Configuration

Reviewed three intentionally flawed Spring Security configurations to identify security weaknesses.

### 2. Identify Security Vulnerabilities

The following issues were identified:

- Unrestricted access using `permitAll()`.
- Missing role-based authorization.
- Incorrect CORS configuration.
- Unsafe CSRF configuration.
- Incorrect session management.
- Hard-coded and weak JWT secret keys.
- Missing JWT signature validation.
- Missing token expiration validation.
- Logging sensitive JWT tokens.
- Unsafe role assignment.

### 3. Correct Security Issues

Suggested and documented corrections:

- Apply authentication and authorization rules.
- Use `hasRole("ADMIN")` for administrator-only endpoints.
- Configure specific trusted CORS origins.
- Use stateless session management for Bearer-token APIs.
- Store JWT secrets securely using environment variables.
- Validate JWT signatures and expiration.
- Avoid logging sensitive information.
- Perform server-side resource ownership checks.

### 4. AI-Assisted Code Review

Used ChatGPT to assist with reviewing security configurations and identifying potential vulnerabilities.

AI-generated suggestions were reviewed to understand the security risks and determine appropriate corrections.

### 5. Verification

Reviewed the expected security behaviour for the following scenarios:

- Unauthenticated requests to protected endpoints.
- USER access to ADMIN-only endpoints.
- ADMIN access to authorized endpoints.
- Expired JWT tokens.
- Tampered JWT tokens.
- Requests from untrusted origins.
- Exposure of sensitive information in application logs.

## Learning Outcomes

- Understood common Spring Security configuration mistakes.
- Learned the importance of authentication and authorization.
- Understood secure CORS and CSRF configuration.
- Learned how to protect JWT signing secrets.
- Understood JWT signature and expiration validation.
- Learned the importance of stateless authentication.
- Improved the ability to review and verify AI-generated code.
- Understood responsible AI usage in software development.

## Conclusion

Successfully completed the Day 39 Flaw Hunt exercise by reviewing intentionally flawed Spring Security configurations, identifying potential security vulnerabilities, and documenting suitable corrections.
