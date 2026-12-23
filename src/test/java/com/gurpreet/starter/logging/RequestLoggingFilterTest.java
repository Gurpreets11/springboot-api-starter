package com.gurpreet.starter.logging;

import com.gurpreet.starter.autoconfigure.LoggingProperties;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;

class RequestLoggingFilterTest {
    @Test void invalidIdReplacedAndMdcRestored() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/items");
        request.addHeader("X-Request-Id", "x".repeat(65));
        var response = new MockHttpServletResponse();
        var filter = new RequestLoggingFilter(new LoggingProperties());
        MDC.put("requestId", "previous");
        try {
            filter.doFilter(request, response, (req, res) -> {
                assertEquals(response.getHeader("X-Request-Id"), MDC.get("requestId"));
                assertEquals(36, MDC.get("requestId").length());
            });
            assertEquals("previous", MDC.get("requestId"));
        } finally { MDC.remove("requestId"); }
    }
}
