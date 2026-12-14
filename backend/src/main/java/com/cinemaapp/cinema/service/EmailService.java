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
                <!DOCTYPE html>
                <html>
                <body style="
                    margin: 0;
                    padding: 30px 10px;
                    background-color: #08090a;
                    font-family: Arial, Helvetica, sans-serif;
                ">

                    <div style="
                        max-width: 550px;
                        margin: auto;
                        background-color: #151619;
                        border-radius: 12px;
                        overflow: hidden;
                        border: 1px solid #292a2e;
                    ">

                        <!-- Header -->
                        <div style="
                            background-color: #f45642;
                            padding: 25px;
                            text-align: center;
                        ">
                            <h1 style="
                                color: white;
                                margin: 0;
                                font-size: 30px;
                                letter-spacing: 2px;
                            ">MOVIO</h1>

                            <p style="
                                color: white;
                                margin: 8px 0 0;
                                font-size: 13px;
                            ">YOUR MOVIE EXPERIENCE</p>
                        </div>

                        <!-- Booking Confirmation -->
                        <div style="
                            padding: 30px 25px;
                            text-align: center;
                        ">
                            <h2 style="
                                color: #ffffff;
                                margin: 0 0 12px;
                                font-size: 24px;
                            ">Booking Confirmed!</h2>

                            <p style="
                                color: #b8b8b8;
                                font-size: 14px;
                                line-height: 1.6;
                                margin: 0;
                            ">
                                Your booking has been successfully confirmed.
                                Get ready to enjoy your movie!
                            </p>
                        </div>

                        <!-- Booking Details -->
                        <div style="
                            margin: 0 25px;
                            padding: 22px;
                            background-color: #202125;
                            border-radius: 8px;
                            border-left: 4px solid #f45642;
                        ">
                            <h3 style="
                                color: #f45642;
                                margin: 0 0 20px;
                                font-size: 17px;
                            ">BOOKING DETAILS</h3>

                            <p style="
                                color: #999999;
                                font-size: 12px;
                                margin: 12px 0 5px;
                            ">
                                MOVIE
                            </p>

                            <p style="
                                color: white;
                                font-size: 18px;
                                font-weight: bold;
                                margin: 0;
                            ">%s</p>

                            <table style="
                                width: 100%%;
                                margin-top: 20px;
                                border-collapse: collapse;
                            ">
                                <tr>
                                    <td style="
                                        width: 50%%;
                                        vertical-align: top;
                                    ">
                                        <p style="
                                            color: #999999;
                                            font-size: 12px;
                                            margin: 0 0 6px;
                                        ">
                                            DATE
                                        </p>

                                        <p style="
                                            color: white;
                                            font-size: 15px;
                                            margin: 0;
                                        ">
                                            %s
                                        </p>
                                    </td>

                                    <td style="
                                        width: 50%%;
                                        vertical-align: top;
                                    ">
                                        <p style="
                                            color: #999999;
                                            font-size: 12px;
                                            margin: 0 0 6px;
                                        ">
                                            TIME
                                        </p>

                                        <p style="
                                            color: white;
                                            font-size: 15px;
                                            margin: 0;
                                        ">
                                            %s
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </div>

                        <!-- QR Code -->
                        <div style="
                            padding: 30px 20px;
                            text-align: center;
                        ">
                            <h3 style="
                                color: white;
                                margin: 0 0 10px;
                                font-size: 18px;
                            ">Your Booking QR Code</h3>

                            <p style="
                                color: #b8b8b8;
                                font-size: 13px;
                                margin: 0 0 20px;
                            ">
                                Present this QR code at the cinema counter.
                            </p>

                            <div style="
                                display: inline-block;
                                background-color: white;
                                padding: 15px;
                                border-radius: 10px;
                            ">
                                <img
                                    src="cid:bookingQr"
                                    alt="Booking QR Code"
                                    width="220"
                                    height="220"
                                    style="display: block;"
                                />
                            </div>
                        </div>

                        <!-- Footer -->
                        <div style="
                            background-color: #202125;
                            padding: 20px;
                            text-align: center;
                        ">
                            <p style="
                                color: white;
                                font-size: 14px;
                                margin: 0 0 8px;
                            ">
                                Thank you for choosing Movio!
                            </p>

                            <p style="
                                color: #888888;
                                font-size: 11px;
                                margin: 0;
                            ">
                                Enjoy your movie experience.
                            </p>
                        </div>

                    </div>

                </body>
                </html>
                """.formatted(
                movieTitle,
                event.showDate(),
                event.showTime()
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