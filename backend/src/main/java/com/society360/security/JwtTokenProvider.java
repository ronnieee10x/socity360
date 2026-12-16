package com.society360.security;

import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKey key;
    private final long jwtExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtTokenProvider(
            @Value("${society360.jwt.secret:}") String jwtSecret,
            @Value("${society360.jwt.access-token-expiration-ms:3600000}") long jwtExpirationMs,
            @Value("${society360.jwt.refresh-token-expiration-ms:604800000}") long refreshTokenExpirationMs) {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException(
                    "JWT_SECRET is missing or blank. Configure a Base64-encoded key of at least 32 bytes " +
                    "(e.g. generate with: openssl rand -base64 48)."
            );
        }

        final byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(jwtSecret.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "JWT_SECRET must be valid standard Base64. Generate one with: openssl rand -base64 48",
                    ex
            );
        }

        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET decoded length is " + keyBytes.length + " bytes, but HMAC-SHA256 requires at least " +
                    MIN_SECRET_BYTES + " bytes (256 bits). Generate a valid secret with: openssl rand -base64 48"
            );
        }

        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpirationMs = jwtExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    public String generateAccessToken(UserAccount user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        String scope = "PENDING_VERIFICATION".equalsIgnoreCase(user.getStatus()) ? "ONBOARDING" : "FULL";

        JwtBuilder builder = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .claim("type", "access")
                .claim("scope", scope)
                .claim("email", user.getEmail())
                .claim("fullName", user.getFullName())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key);

        if (user.getSocietyId() != null) {
            builder.claim("societyId", user.getSocietyId().toString());
        }

        return builder.compact();
    }

    public String generateRefreshToken(UserAccount user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpirationMs);

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getTokenType(String token) {
        return getClaimsFromToken(token).get("type", String.class);
    }

    public String getTokenId(String token) {
        return getClaimsFromToken(token).getId();
    }

    public UUID getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return UUID.fromString(claims.getSubject());
    }

    public Role getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return Role.valueOf(claims.get("role", String.class));
    }

    public UUID getSocietyIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        String societyIdStr = claims.get("societyId", String.class);
        return (societyIdStr != null && !societyIdStr.isBlank()) ? UUID.fromString(societyIdStr) : null;
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        }
        return false;
    }
}
