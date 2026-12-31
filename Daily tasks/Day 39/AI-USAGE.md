## AI Tool Used

- Tool: ChatGPT
- Purpose: Security code review, identifying vulnerabilities, and suggesting secure corrections.

## AI Usage

AI assistance was used for the following activities:

1. Reviewed Spring Security configuration code.
2. Identified security weaknesses in authentication and authorization rules.
3. Analysed incorrect use of `permitAll()` and `authenticated()`.
4. Reviewed CSRF and CORS configurations.
5. Identified problems with hard-coded JWT secret keys.
6. Checked JWT signature and expiration validation.
7. Reviewed the use of session management in stateless applications.
8. Suggested improvements to follow secure coding practices.

## Security Issues Identified

| No. | Security Issue | Suggested Correction |
|---|---|---|
| 1 | All API endpoints were publicly accessible. | Apply proper authentication and authorization rules. |
| 2 | ADMIN endpoints required only authentication. | Use `hasRole("ADMIN")`. |
| 3 | Wildcard CORS origin was combined with credentials. | Configure specific trusted origins. |
| 4 | Incorrect session management for JWT authentication. | Use stateless session management. |
| 5 | Weak JWT secret was hard-coded. | Store a strong secret in an environment variable or secret manager. |
| 6 | JWT signature validation was missing. | Verify the token signature using a trusted signing key. |
| 7 | Token expiration was not properly checked. | Validate the expiration claim. |
| 8 | JWT tokens were printed in application logs. | Never log sensitive tokens or secrets. |
| 9 | ADMIN role was assigned directly during token generation. | Derive roles from trusted user data after authentication. |

## Verification Process

After reviewing the AI suggestions, the security corrections were checked against the expected behaviour.

The following scenarios were considered:

- Unauthenticated users should not access protected APIs.
- USER should not access ADMIN-only APIs.
- ADMIN should access authorized ADMIN endpoints.
- Expired JWT tokens should be rejected.
- Tampered JWT tokens should be rejected.
- Untrusted origins should not be allowed through the configured CORS policy.
- Sensitive tokens and secret keys should not appear in application logs.

