package com.gurpreet.starter.security;

import com.gurpreet.starter.autoconfigure.JwtProperties;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {
    private JwtProperties properties() {
        var p = new JwtProperties();
        p.setSecret("test-only-secret-0123456789-abcdefghijklmnopqrstuvwxyz");
        return p;
    }
    @Test void separatesTokenTypes() {
        var provider = new JwtTokenProvider(properties());
        var access = provider.generateAccessToken("alice", List.of("ROLE_USER"));
        var refresh = provider.generateRefreshToken("alice");
        assertTrue(provider.validateAccessToken(access));
        assertFalse(provider.validateAccessToken(refresh));
        assertTrue(provider.validateRefreshToken(refresh));
        assertFalse(provider.validateRefreshToken(access));
        assertEquals(List.of("ROLE_USER"), provider.parseAccessToken(access).roles());
        assertEquals("alice", provider.parseRefreshToken(refresh));
    }
    @Test void rejectsMissingAndWeakSecrets() {
        assertThrows(IllegalArgumentException.class, () -> new JwtTokenProvider(new JwtProperties()));
        var p = properties(); p.setSecret("short");
        assertThrows(IllegalArgumentException.class, () -> new JwtTokenProvider(p));
    }
    @Test void rejectsInvalidTokensAndWrongKey() {
        var provider = new JwtTokenProvider(properties());
        assertFalse(provider.validateAccessToken("invalid"));
        var p = properties(); p.setSecret("another-test-only-secret-abcdefghijklmnopqrstuvwxyz");
        assertFalse(new JwtTokenProvider(p).validateAccessToken(provider.generateAccessToken("alice", List.of())));
    }
    @Test void rejectsInvalidExpiry() {
        var p = properties(); p.setExpirationMs(0);
        assertThrows(IllegalArgumentException.class, () -> new JwtTokenProvider(p));
    }
    @Test void generatesDistinctRefreshTokens() {
        var provider = new JwtTokenProvider(properties());
        assertNotEquals(provider.generateRefreshToken("alice"), provider.generateRefreshToken("alice"));
    }
}
