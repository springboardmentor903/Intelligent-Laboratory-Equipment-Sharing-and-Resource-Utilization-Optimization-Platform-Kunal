
package com.labresource.platform.user.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class PasswordResetEmailService {

    private static final Logger log =
            LoggerFactory.getLogger(PasswordResetEmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public PasswordResetEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendResetEmail(String email, String rawToken) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email is required."
            );
        }

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Password reset token is required."
            );
        }

        if (fromEmail == null || fromEmail.isBlank()) {
            throw new IllegalStateException(
                    "MAIL_USERNAME is not configured."
            );
        }

        if (frontendUrl == null || frontendUrl.isBlank()) {
            throw new IllegalStateException(
                    "FRONTEND_URL is not configured."
            );
        }

        String baseUrl = frontendUrl.trim().replaceAll("/+$", "");

        String encodedToken = URLEncoder.encode(
                rawToken,
                StandardCharsets.UTF_8
        );

        String resetLink = baseUrl
                + "/reset-password?token="
                + encodedToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail.trim());
        message.setTo(email.trim());
        message.setSubject(
                "Lab Resource Platform - Password Reset"
        );

        message.setText(
                "Hello,\n\n"
                        + "We received a request to reset your password.\n\n"
                        + "Use the link below to reset your password:\n\n"
                        + resetLink
                        + "\n\nThis link will expire in 30 minutes.\n\n"
                        + "If you did not request this, please ignore this email.\n\n"
                        + "Lab Resource Platform Team"
        );

        try {
            mailSender.send(message);

            log.info(
                    "Password reset email sent successfully to {}",
                    email
            );

        } catch (MailException ex) {
            log.error(
                    "Failed to send password reset email to {}",
                    email,
                    ex
            );

            throw new IllegalStateException(
                    "Password reset email could not be sent. "
                            + "Please try again later.",
                    ex
            );
        }
    }
}
