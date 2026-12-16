
package com.expenseanalyzer.backend;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String email, String token) {

        // Frontend password-reset page
        String resetLink =
                "http://127.0.0.1:5500/frontend/auth.html?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("SpendWise AI - Password Reset");

        message.setText(
                "Hello,\n\n"
                + "We received a request to reset your SpendWise AI password.\n\n"
                + "Click the link below to reset your password:\n\n"
                + resetLink + "\n\n"
                + "This link will expire in 15 minutes.\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Regards,\n"
                + "SpendWise AI Team"
        );

        mailSender.send(message);
    }
}