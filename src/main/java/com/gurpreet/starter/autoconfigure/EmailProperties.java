package com.gurpreet.starter.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * gurpreet:
 *   starter:
 *     email:
 *       enabled: false          # false = NoOpEmailService (logs instead of sending) - safe default for dev
 *       from-address: "no-reply@yourapp.com"
 *       from-name: "Your App"
 *
 * Actual SMTP connection details (host/port/username/password) use
 * Spring Boot's standard spring.mail.* properties, not these - this
 * class only controls whether sending is active and the From header.
 */
@Data
@ConfigurationProperties(prefix = "gurpreet.starter.email")
public class EmailProperties {

    private boolean enabled = false;
    private String fromAddress = "no-reply@example.com";
    private String fromName = "App";
}
