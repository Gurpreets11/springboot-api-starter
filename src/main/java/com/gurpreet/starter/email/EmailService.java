package com.gurpreet.starter.email;

/** Email delivery contract. Delivery failures propagate to the caller.
 * Disabled email intentionally performs no delivery. Never log message contents.
 */
public interface EmailService {
    void send(String to, String subject, String body);
}
