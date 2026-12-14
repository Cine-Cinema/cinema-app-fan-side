package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.event.BookingEmailEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EmailNotificationListener {

    private final EmailService emailService;
    private final QrCodeService qrCodeService;

    public EmailNotificationListener(
            EmailService emailService,
            QrCodeService qrCodeService
    ) {
        this.emailService = emailService;
        this.qrCodeService = qrCodeService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBookingConfirmation(BookingEmailEvent event) {

        try {
            byte[] qrCode = qrCodeService.generateQrCode(event.reservationId());

            emailService.sendBookingConfirmationEmail(event, qrCode);

            System.out.println(
                    "Booking confirmation email sent to: " + event.recipientEmail()
            );

        } catch (Exception e) {
            System.err.println(
                    "Unable to send booking confirmation email: " + e.getMessage()
            );
        }
    }
}