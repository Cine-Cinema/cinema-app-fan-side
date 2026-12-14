package com.cinemaapp.cinema.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.cinemaapp.cinema.event.BookingEmailEvent;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.web.util.HtmlUtils;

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

    // Password reset-email
    public void sendPasswordResetEmail(String recipientEmail, String resetLink) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recipientEmail);
        message.setSubject("Movio - Reset Your Password");

        message.setText(
                "Hello,\n\n" +
                        "We received a request to reset your Movio account password.\n\n" +
                        "Click the link below to reset your password:\n\n" +
                        resetLink + "\n\n" +
                        "This link will expire in 15 minutes and can only be used once.\n\n" +
                        "If you did not request a password reset, you can ignore this email.\n\n" +
                        "Regards,\n" +
                        "Movio Team"
        );

        mailSender.send(message);
    }

    // Send booking confirmation email
    public void sendBookingConfirmationEmail(
            BookingEmailEvent event,
            byte[] qrCode
    ) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                message,
                true,
                "UTF-8"
        );

        helper.setFrom(senderEmail);
        helper.setTo(event.recipientEmail());

        helper.setSubject("Movio - Booking Confirmation");

        String movieTitle = HtmlUtils.htmlEscape(event.movieTitle());

        String emailContent = """
            <html>
            <body style="font-family: Arial, sans-serif;">

                <h2>Your Booking is Confirmed!</h2>

                <p>Your booking has been successfully confirmed.</p>

                <h3>Booking Details</h3>

                <p><strong>Movie:</strong> %s</p>
                <p><strong>Date:</strong> %s</p>
                <p><strong>Time:</strong> %s</p>

                <h3>Your Booking QR Code</h3>

                <p>Please scan this QR code at the cinema counter.</p>

                <img src="cid:bookingQr"
                     alt="Booking QR Code"
                     width="250"
                     height="250"/>

                <p><strong>Reservation Reference:</strong> %s</p>

                <p>Thank you for choosing Movio!</p>

            </body>
            </html>
            """.formatted(
                movieTitle,
                event.showDate(),
                event.showTime(),
                event.reservationId()
        );

        helper.setText(emailContent, true);

        helper.addInline(
                "bookingQr",
                new ByteArrayResource(qrCode),
                "image/png"
        );

        mailSender.send(message);
    }
}