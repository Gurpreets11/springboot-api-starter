package com.gurpreet.starter.email;

/**
 * Generic email-sending contract. Two implementations are auto-registered
 * based on gurpreet.starter.email.enabled:
 *  - true  -> SmtpEmailService (real sending via JavaMailSender)
 *  - false -> NoOpEmailService (logs the email instead - safe default,
 *             so local dev works without SMTP credentials configured)
 *
 * Consuming projects can also override with a completely different
 * implementation (e.g. AWS SES, SendGrid API) by defining their own
 * EmailService bean - both defaults use @ConditionalOnMissingBean.
 */
public interface EmailService {
    void send(String to, String subject, String body);
}
