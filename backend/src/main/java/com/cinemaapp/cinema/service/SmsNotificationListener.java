package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.event.BookingConfirmationEvent;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SmsNotificationListener {

    private final SmsService smsService;

    public SmsNotificationListener(SmsService smsService) {
        this.smsService = smsService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)         // Execute this method only after the database transaction successfully commits.
                                                                               // - If the reservation is saved successfully, the listener sends the SMS.
                                                                               // - If the reservation transaction rolls back, the listener does not send the SMS.
    public void handleBookingConfirmation(BookingConfirmationEvent event) {

        try {

            smsService.sendBookingConfirmation(
                    event.phone(),
                    event.message()
            );

        } catch (Exception e) {

            System.err.println(
                    "Unable to send booking confirmation SMS: "
                            + e.getMessage()
            );

        }
    }
}