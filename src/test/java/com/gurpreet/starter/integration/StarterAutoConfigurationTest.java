package com.gurpreet.starter.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gurpreet.starter.autoconfigure.StarterAutoConfiguration;
import com.gurpreet.starter.email.EmailService;
import com.gurpreet.starter.email.NoOpEmailService;
import com.gurpreet.starter.exception.GlobalExceptionHandler;
import com.gurpreet.starter.logging.RequestLoggingFilter;
import com.gurpreet.starter.ratelimit.RateLimitFilter;
import com.gurpreet.starter.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

class StarterAutoConfigurationTest {
    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(StarterAutoConfiguration.class))
            .withBean(ObjectMapper.class, () -> new ObjectMapper().findAndRegisterModules())
            .withPropertyValues("gurpreet.starter.jwt.secret=integration-test-only-secret-0123456789");

    @Test
    void servletContextRegistersDefaults() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(JwtTokenProvider.class);
            assertThat(context).hasSingleBean(SecurityFilterChain.class);
            assertThat(context.getBean("corsConfigurationSource")).isInstanceOf(CorsConfigurationSource.class);
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            assertThat(context).hasSingleBean(RateLimitFilter.class);
            assertThat(context).hasSingleBean(RequestLoggingFilter.class);
            assertThat(context.getBean(EmailService.class)).isInstanceOf(NoOpEmailService.class);
        });
    }

    @Test
    void optionalFeaturesCanBeDisabled() {
        runner.withPropertyValues("gurpreet.starter.rate-limit.enabled=false",
                "gurpreet.starter.logging.enabled=false", "gurpreet.starter.exception.enabled=false")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(RateLimitFilter.class);
                    assertThat(context).doesNotHaveBean(RequestLoggingFilter.class);
                    assertThat(context).doesNotHaveBean(GlobalExceptionHandler.class);
                });
    }

    @Test
    void customEmailServiceTakesPrecedence() {
        EmailService custom = (to, subject, body) -> {};
        runner.withBean(EmailService.class, () -> custom).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(EmailService.class);
            assertThat(context.getBean(EmailService.class)).isSameAs(custom);
        });
    }

    @Test
    void nonWebContextDoesNotActivateStarter() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(StarterAutoConfiguration.class))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(JwtTokenProvider.class);
                });
    }
}
