# Task 5: Security review of a sample configuration

## Sample (deliberately weak)

```java
http.csrf().disable()
    .cors().configurationSource(r -> { var c = new CorsConfiguration();
        c.addAllowedOrigin("*"); c.addAllowedMethod("*"); c.setAllowCredentials(true); return c; })
    .and().authorizeRequests()
        .antMatchers("/actuator/**", "/h2-console/**").permitAll()
        .antMatchers("/api/**").permitAll()
        .anyRequest().authenticated();
http.headers().frameOptions().disable();

@Bean PasswordEncoder pe() { return NoOpPasswordEncoder.getInstance(); }
String SECRET = "secret123";   // hardcoded
// token built without .expiration(...)
log.info("Login OK for {} token={}", username, token);
```

## Weaknesses and fixes

| # | Weakness | Fix |
|---|----------|-----|
| 1 | `/api/**` is `permitAll`, so the API is effectively unauthenticated | Default-deny with `anyRequest().authenticated()` and explicit public paths only |
| 2 | `NoOpPasswordEncoder` stores plaintext passwords | Use BCrypt or Argon2 |
| 3 | Hardcoded, short secret (`secret123`) is guessable and brute-forceable | Use at least 256 bits of randomness from an env var or secret manager, and rotate it |
| 4 | Token has no expiry, so a leaked token works forever | Short `exp` plus a refresh-token strategy |
| 5 | The token is written to the logs | Never log tokens, passwords or secrets |
| 6 | CORS allows any origin with credentials | Allow-list the exact frontend origin(s) only |
| 7 | `/actuator/**` and `/h2-console/**` are public and frame options are disabled | Restrict actuator to admins or an internal network, disable the H2 console outside dev, keep clickjacking protection |
| 8 | No rate limiting or lockout on login | Throttle by IP and account, add alerts on repeated failures |
| 9 | Authorization is only on URLs, with no object-level checks | Enforce ownership server-side, e.g. a student may read only their own record (`@PreAuthorize`) |
| 10 | Frontend stores the JWT in `localStorage` | Prefer `HttpOnly` cookies, or at least add a strict CSP to reduce XSS exposure |

## Checklist against MY implementation (fill in)

| Control | Status (yes / no / partial) | Notes |
|---------|-----------------------------|-------|
| Default-deny (`anyRequest().authenticated()`) | | |
| Passwords hashed with BCrypt | | |
| JWT secret from env var, at least 256 bits | | |
| Access token has expiry | | |
| Tokens and passwords never logged | | |
| CORS restricted to known origin | | |
| Actuator / H2 console locked down | | |
| Login rate limiting | | |
| Object-level authorization (own records only) | | |
| Token storage on frontend | | |
