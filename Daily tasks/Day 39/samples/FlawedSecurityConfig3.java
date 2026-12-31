// TRAINING SAMPLE 3 — INTENTIONALLY FLAWED. DO NOT USE IN PRODUCTION.
@Component
public class FlawedJwtService {

    // Weak, hard-coded secret. It is exposed in source control.
    private static final String SECRET = "secret123";

    public Claims readToken(String token) {
        // Parses without an explicit, trusted signature-verification key.
        return Jwts.parser()
                .build()
                .parseClaimsJwt(token)
                .getPayload();
    }

    public String createToken(String username) {
        return Jwts.builder()
                .subject(username)
                .claim("role", "ADMIN")
                .compact();
    }

    public void logToken(String token) {
        // Sensitive credential is written to application logs.
        System.out.println("Received token: " + token);
    }
}

// Review prompts:
// 1. Is the secret strong and kept outside source control?
// 2. Is the token signature verified?
// 3. Is token expiration enforced?
// 4. Is the ADMIN role being assigned safely?
// 5. Should raw tokens be logged?
