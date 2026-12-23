package com.gurpreet.starter;

import com.gurpreet.starter.request.PageableRequest;
import com.gurpreet.starter.util.StringUtils;
import com.gurpreet.starter.validation.NotBlankIfPresent;
import com.gurpreet.starter.validation.ValidEnum;
import com.gurpreet.starter.security.SecurityUtils;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;

class Phase5UtilitiesTest {
    enum Status { ACTIVE }
    static class Input {
        @ValidEnum(enumClass = Status.class) String status;
        @NotBlankIfPresent String name;
    }
    @Test void pagination() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var request = new PageableRequest();
            assertTrue(validator.validate(request).isEmpty());
            request.setSize(101);
            request.setSortBy("id desc");
            request.setSortDirection("invalid");
            assertEquals(3, validator.validate(request).size());
        }
    }
    @Test void optionalValidation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var input = new Input();
            assertTrue(validator.validate(input).isEmpty());
            input.status = "ACTIVE";
            input.name = "valid";
            assertTrue(validator.validate(input).isEmpty());
            input.status = "active";
            input.name = "\u2003";
            assertEquals(2, validator.validate(input).size());
        }
    }
    @Test void masking() {
        assertEquals("****", StringUtils.mask("1234", 4));
        assertEquals("**34", StringUtils.mask("1234", 2));
        assertEquals("*a", StringUtils.mask("😀a", 1));
        assertNull(StringUtils.mask(null, 2));
        assertThrows(IllegalArgumentException.class, () -> StringUtils.mask("abc", -1));
        assertTrue(StringUtils.isBlank("\u2003"));
    }
    @Test void anonymousAuthentication() {
        try {
            SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                    "key", "guest", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
            assertFalse(SecurityUtils.isAuthenticated());
        } finally { SecurityContextHolder.clearContext(); }
    }
}
