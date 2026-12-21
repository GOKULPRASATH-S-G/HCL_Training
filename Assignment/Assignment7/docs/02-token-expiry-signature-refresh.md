# Task 4: Token expiry, signature validation, refresh-token risks

## Expiry
The `exp` claim limits how long a stolen token is useful. Because JWTs are stateless, the server
cannot cancel one before it expires. That is why access tokens should be short-lived
(5 to 15 minutes).

## Signature validation
The token is `header.payload.signature`. The server recomputes the HMAC of the header and payload
with its secret and compares it to the signature. If anyone edits the payload, for example changing
`STUDENT` to `ADMIN`, the signature no longer matches and the token is rejected. Two points follow:

- The payload is only Base64-encoded, not encrypted, so never put sensitive data in it.
- The server must fix the expected algorithm and reject `alg: none`. The JJWT parser with
  `verifyWith(key)` does this.

## Refresh-token risks
A refresh token lives much longer than an access token, so stealing one gives an attacker
long-term access. The main mitigations are:

- Store it in an `HttpOnly; Secure; SameSite` cookie, not `localStorage`.
- Rotate it on every use, and detect reuse of an old one.
- Store it server-side, hashed, so it can be revoked on logout or compromise.
- Give it a bounded lifetime and bind it to the user and device.
