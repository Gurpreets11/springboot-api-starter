package com.gurpreet.starter.email;

import com.gurpreet.starter.autoconfigure.EmailProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Slf4j
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {

    private final JavaMailSender javaMailSender;
    private final EmailProperties emailProperties;

    @Override
    public void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailProperties.getFromAddress());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
            log.info("Email sent to [{}] with subject [{}]", to, subject);
        } catch (Exception ex) {
            // Never let email failure break the calling request (e.g. registration
            // shouldn't fail just because a welcome email couldn't be sent).
            log.error("Failed to send email to [{}]: {}", to, ex.getMessage());
        }
    }
}
