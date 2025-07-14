package com.personal_finance.personal_finance.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    @Value("${app.base-url}")
    private String appBaseUrl;

    @Value("${spring.mail.username}")
    private String adminEmail;

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String recipientEmail, String token) {
        String resetLink = appBaseUrl + "/api/v1/auth/reset-password?token=" + token;
        String subject = "Password Reset Request for Your Financial App Account";
        String body = String.format(
                "Dear User,\n\n" +
                        "You have requested to reset your password. Please click on the following link to reset your password:\n\n" +
                        "%s\n\n" +
                        "This link will expire in 15 minutes.\n\n" +
                        "If you did not request a password reset, please ignore this email.\n\n" +
                        "Sincerely,\n" +
                        "The Financial App Team", resetLink);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(adminEmail);
        message.setTo(recipientEmail);
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", recipientEmail);
        } catch (MailException e) {
            log.error("Failed to send password reset email to {}: {}", recipientEmail, e.getMessage(), e);
        }
    }
}