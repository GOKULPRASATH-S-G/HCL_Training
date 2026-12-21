# Task 1: Login-to-protected-request flow

```
Client                      Spring Boot API                     Auth components
  |  POST /api/auth/login        |                                     |
  |  {username, password} ------>|  AuthenticationManager ------------>| load user, BCrypt check
  |                              |<------------------------------------| OK (or BadCredentials)
  |                              |  JwtService.generateToken()         | sign with secret (HS256)
  |<---- 200 {token, expiresIn} -|                                     |
  |                              |                                     |
  |  GET /api/students           |                                     |
  |  Authorization: Bearer <JWT> |  JwtAuthFilter                      |
  |                              |   1. read header                    |
  |                              |   2. verify signature + expiry      |
  |                              |   3. load user, set SecurityContext |
  |                              |  URL/role rules (hasRole)           |
  |                              |  Controller -> Service -> Repo      |
  |<---- 200 JSON ---------------|                                     |
  |                              |                                     |
  |  (no/invalid token) -------->|  -> 401 Unauthorized                |
  |  (valid token, wrong role) ->|  -> 403 Forbidden                   |
```

(Redraw this in draw.io or by hand if your instructor wants a drawn diagram.)

## Explanation

- **Authentication** proves who you are. It happens once, at login, and produces a signed token.
- **Every later request** carries the token. The server stays stateless, with no session.
- **Authorization** decides what you can do. It checks the role claim and the URL rules.
- **401** means "I don't know who you are." **403** means "I know who you are, but you can't do this."
