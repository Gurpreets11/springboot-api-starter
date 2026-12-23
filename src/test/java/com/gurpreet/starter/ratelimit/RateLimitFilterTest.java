package com.gurpreet.starter.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gurpreet.starter.autoconfigure.RateLimitProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;

class RateLimitFilterTest {
    @Test void forwardedHeaderCannotBypassLimit() throws Exception {
        var properties = new RateLimitProperties();
        properties.setCapacity(1);
        properties.setRefillDurationSeconds(3600);
        properties.setRefillTokens(1);
        var filter = new RateLimitFilter(properties, new ObjectMapper().findAndRegisterModules());
        for (int i = 0; i < 2; i++) {
            var request = new MockHttpServletRequest("GET", "/api/items");
            request.setRemoteAddr("192.0.2.1");
            request.addHeader("X-Forwarded-For", "192.0.2." + (i + 2));
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertEquals(i == 0 ? 200 : 429, response.getStatus());
            if (i == 1) assertNotNull(response.getHeader("Retry-After"));
        }
    }
    @Test void newClientsRejectedAtStorageLimit() throws Exception {
        var properties = new RateLimitProperties();
        properties.setMaxBuckets(1);
        var filter = new RateLimitFilter(properties, new ObjectMapper().findAndRegisterModules());
        for (int i = 0; i < 2; i++) {
            var request = new MockHttpServletRequest("GET", "/api/items");
            request.setRemoteAddr("192.0.2." + (i + 1));
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertEquals(i == 0 ? 200 : 429, response.getStatus());
        }
    }
}
