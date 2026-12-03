package com.cinemaapp.cinema.event;

public record BookingConfirmationEvent(
        String phone,
        String message
) {
}