
package backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key = Keys.hmacShaKeyFor(
        "KrikbuzzLiveSecretKey2026ForJWTAuthentication123456"
            .getBytes(StandardCharsets.UTF_8)
    );

    public String generateToken(String email, String role) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
            .subject(email)
            .claim("role", role)
            .issuedAt(new Date(now))
            .expiration(new Date(now + 86400000))
            .signWith(key)
            .compact();
    }

    public String extractEmail(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public String extractRole(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("role", String.class);
    }
}
