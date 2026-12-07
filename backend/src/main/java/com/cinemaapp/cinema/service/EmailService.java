package com.cinemaapp.cinema.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send OTP to the user's email
    public void sendOtpEmail(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Movio - Email Verification");

        message.setText(
                "Hello,\n\n" +
                        "Thank you for registering with Movio!\n\n" +
                        "Your email verification OTP is: " + otp + "\n\n" +
                        "Please use this OTP to complete your registration.\n\n" +
                        "If you did not request this, please ignore this email.\n\n" +
                        "Thank you,\n" +
                        "Movio Team"
        );

        mailSender.send(message);
    }
}