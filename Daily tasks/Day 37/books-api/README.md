# Day 37 – Authentication & Authorization with Spring Security

## Overview
This task focuses on implementing authentication and authorization in a Spring Boot application using Spring Security. It covers securing REST APIs, managing user roles, password encryption, and controlling access to endpoints.

## Concepts Covered

1. **Authentication** – Verifying the identity of a user.
2. **Authorization** – Checking whether a user has permission to access a resource.
3. **Spring Security Filter Chain** – Processes incoming HTTP requests and applies security rules.
4. **SecurityFilterChain** – Configures application security and endpoint access.
5. **UserDetailsService** – Loads user information during authentication.
6. **BCrypt Password Encoder** – Encrypts passwords securely using hashing.
7. **Roles and Authorities** – Define user permissions such as USER and ADMIN.
8. **Method-Level Security** – Controls access to individual methods using `@PreAuthorize`.
9. **CSRF** – Protects applications against Cross-Site Request Forgery attacks.
10. **CORS** – Controls cross-origin requests between frontend and backend applications.

## Hands-on Task

Implemented Spring Security concepts by securing a Books REST API.

### Implementation
- Configured Spring Security using `SecurityFilterChain`.
- Created database-based user authentication.
- Implemented password hashing using BCrypt.
- Defined USER and ADMIN roles.
- Configured URL-based access restrictions.
- Applied method-level authorization using `@PreAuthorize`.
- Configured custom JSON responses for unauthorized and forbidden requests.
- Tested secured endpoints using Postman.

## Project Integration – Pet Adoption & Veterinary Clinic Portal

Integrated authentication and authorization into the existing microservices-based project.

### Implementation
- Created an authentication service.
- Managed users and their roles.
- Secured application endpoints.
- Implemented role-based access control.
- Restricted sensitive operations to authorized users.
- Ensured protected APIs require valid authentication.


## Conclusion

Day 37 provided practical knowledge of Spring Security and its role in protecting REST APIs. The implementation demonstrated user authentication, password security, and role-based authorization in a Spring Boot microservices application.