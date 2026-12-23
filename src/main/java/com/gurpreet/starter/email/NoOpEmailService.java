package com.gurpreet.starter.email;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NoOpEmailService implements EmailService {
    @Override
    public void send(String to, String subject, String body) {
        log.debug("Email delivery skipped: email disabled");
    }
}
