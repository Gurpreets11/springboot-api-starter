package com.gurpreet.starter.security;

import com.gurpreet.starter.autoconfigure.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class JwtTokenProvider {
    private final JwtProperties properties;
    private final SecretKey key;
    private final JwtParser parser;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        String secret = properties.getSecret();
        if (secret == null || secret.isBlank() || secret.startsWith("REPLACE_ME")
                || secret.startsWith("CHANGE_ME") || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("Configure a random JWT secret of at least 32 UTF-8 bytes");
        }
        if (properties.getExpirationMs() <= 0 || properties.getRefreshExpirationMs() <= 0
                || properties.getHeader() == null || properties.getHeader().isBlank()
                || properties.getPrefix() == null || properties.getPrefix().isBlank()) {
            throw new IllegalArgumentException("Invalid JWT expiry or header configuration");
        }
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        parser = Jwts.parser().verifyWith(key).build();
    }

    public String generateAccessToken(Authentication authentication) {
        return generateAccessToken(authentication.getName(), authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
    }

    public String generateAccessToken(String username, List<String> roles) {
        return buildToken(username, roles, properties.getExpirationMs(), "access");
    }

    public String generateRefreshToken(String username) {
        return buildToken(username, List.of(), properties.getRefreshExpirationMs(), "refresh");
    }

    private String buildToken(String username, List<String> roles, long expiryMs, String type) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username required");
        Date now = new Date();
        return Jwts.builder().subject(username).id(UUID.randomUUID().toString())
                .claim("token_type", type).claim("roles", List.copyOf(roles))
                .issuedAt(now).expiration(new Date(Math.addExact(now.getTime(), expiryMs)))
                .signWith(key).compact();
    }

    public record AccessToken(String username, List<String> roles) {}

    public AccessToken parseAccessToken(String token) {
        Claims claims = parseTyped(token, "access");
        if (!(claims.get("roles") instanceof List<?> roles)
                || roles.stream().anyMatch(role -> !(role instanceof String s) || s.isBlank())) {
            throw new JwtException("Invalid authorities");
        }
        return new AccessToken(claims.getSubject(), roles.stream().map(String.class::cast).toList());
    }

    public String parseRefreshToken(String token) {
        return parseTyped(token, "refresh").getSubject();
    }

    private Claims parseTyped(String token, String type) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (!type.equals(claims.get("token_type")) || claims.getExpiration() == null
                || claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new JwtException("Invalid token claims or type");
        }
        return claims;
    }

    public boolean validateAccessToken(String token) {
        try { parseAccessToken(token); return true; }
        catch (JwtException | IllegalArgumentException ex) { return false; }
    }

    public boolean validateRefreshToken(String token) {
        try { parseRefreshToken(token); return true; }
        catch (JwtException | IllegalArgumentException ex) { return false; }
    }

    /** Legacy method now validates access tokens only. */
    @Deprecated
    public boolean validateToken(String token) { return validateAccessToken(token); }

    public String getUsernameFromToken(String token) { return parseAccessToken(token).username(); }
    public List<String> getRolesFromToken(String token) { return parseAccessToken(token).roles(); }
}
