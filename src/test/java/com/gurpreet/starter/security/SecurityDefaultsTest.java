package com.gurpreet.starter.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gurpreet.starter.autoconfigure.SecurityStarterProperties;
import com.gurpreet.starter.autoconfigure.CorsStarterProperties;
import com.gurpreet.starter.config.CorsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SecurityDefaultsTest {
    @Test void authEndpointsAreExplicit() {
        var paths = new SecurityStarterProperties().getPublicEndpoints();
        assertTrue(paths.contains("/api/auth/login"));
        assertFalse(paths.contains("/api/auth/**"));
        assertFalse(paths.contains("/api/auth/logout"));
    }

    @Test void wildcardCredentialsAreRejected() {
        var properties = new CorsStarterProperties();
        properties.setAllowedOrigins(List.of("*"));
        properties.setAllowCredentials(true);
        assertThrows(IllegalArgumentException.class,
                () -> new CorsConfig(properties).corsConfigurationSource());
    }

    @Test void accessDeniedReturnsJson() throws Exception {
        var mapper = new ObjectMapper().findAndRegisterModules();
        var response = new MockHttpServletResponse();
        new JwtAccessDeniedHandler(mapper).handle(new MockHttpServletRequest(), response,
                new AccessDeniedException("internal detail"));
        assertEquals(403, response.getStatus());
        assertTrue(response.getContentType().startsWith("application/json"));
        assertFalse(response.getContentAsString().contains("internal detail"));
        assertEquals(403, mapper.readTree(response.getContentAsString()).get("statusCode").asInt());
    }
}
