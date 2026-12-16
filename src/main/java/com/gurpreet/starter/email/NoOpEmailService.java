package com.gurpreet.starter.email;

import lombok.extern.slf4j.Slf4j;

/**
 * Default when gurpreet.starter.email.enabled=false (or unset). Logs the
 * email instead of sending it, so local dev works without SMTP setup and
 * you can still see what WOULD have been sent, in the console.
 */
@Slf4j
public class NoOpEmailService implements EmailService {

    @Override
    public void send(String to, String subject, String body) {
        log.info("[EMAIL - NOT SENT, gurpreet.starter.email.enabled=false] To: {} | Subject: {} | Body: {}",
                to, subject, body);
    }
}
