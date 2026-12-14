package com.cinemaapp.cinema.event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BookingEmailEvent(
        String recipientEmail,
        String movieTitle,
        LocalDate showDate,
        LocalTime showTime,
        UUID reservationId
) {}