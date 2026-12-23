package com.gurpreet.starter.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest();

    @Test void preservesMissingParameterStatus() {
        var response = handler.handleGeneric(new MissingServletRequestParameterException("id", "Long"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().getStatusCode()).isEqualTo(400);
    }

    @Test void preservesMethodNotAllowedHeaders() {
        var response = handler.handleGeneric(new HttpRequestMethodNotSupportedException("POST", List.of( "GET")), request);
        assertThat(response.getStatusCode().value()).isEqualTo(405);
        assertThat(response.getHeaders().getAllow()).contains(org.springframework.http.HttpMethod.GET);
    }

    @Test void preservesExplicitStatusWithoutLeakingReason() {
        var response = handler.handleGeneric(new ResponseStatusException(HttpStatus.NOT_FOUND, "private detail"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).doesNotContain("private detail");
    }

    @Test void hidesIllegalArgumentDetails() {
        assertThat(handler.handleIllegalArgument(new IllegalArgumentException("secret")).getBody().getMessage()).doesNotContain("secret");
    }

    @Test void unexpectedExceptionReturnsSafe500() {
        var response = handler.handleGeneric(new IllegalStateException("secret"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().getMessage()).doesNotContain("secret");
    }

    @Test void databaseConflictDoesNotExposeSql() {
        var response = new DataIntegrityExceptionHandler().handleDataIntegrity(new DataIntegrityViolationException("private SQL"));
        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().getMessage()).doesNotContain("private SQL");
    }
}
