package org.pranav.naukri.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.pranav.naukri.security.AuthUser;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/** Issues and checks the HMAC-signed JWTs handed out by /auth/login (HS256/384/512, chosen from the key length). */
@Component
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtUtil(JwtProperties properties) {
        this.properties = properties;
        // Throws WeakKeyException at startup if the secret is shorter than 256 bits.
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    public String generateToken(AuthUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(properties.issuer())
                .subject(user.email())
                .claim(CLAIM_USER_ID, user.id())
                .claim(CLAIM_ROLE, user.role())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.expiration())))
                .signWith(key)
                .compact();
    }

    /**
     * @return the user the token was issued to
     * @throws JwtException if the token is malformed, tampered with, expired or from another issuer
     */
    public AuthUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Long userId = claims.get(CLAIM_USER_ID, Long.class);
        String role = claims.get(CLAIM_ROLE, String.class);
        if (userId == null || role == null || claims.getSubject() == null) {
            throw new JwtException("Token is missing required claims");
        }
        return new AuthUser(userId, claims.getSubject(), role);
    }
}
