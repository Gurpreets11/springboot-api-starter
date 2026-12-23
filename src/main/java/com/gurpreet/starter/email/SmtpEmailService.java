package com.gurpreet.starter.email;

import com.gurpreet.starter.autoconfigure.EmailProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {
    private final JavaMailSender javaMailSender;
    private final EmailProperties emailProperties;
    @Override
    public void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(emailProperties.getFromAddress());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            javaMailSender.send(message);
        } catch (org.springframework.mail.MailException ex) {
            // Do not propagate SMTP diagnostics containing recipient or message details.
            throw new org.springframework.mail.MailSendException("Email delivery failed");
        }
    }
}
