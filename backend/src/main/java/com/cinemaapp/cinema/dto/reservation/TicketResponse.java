package com.cinemaapp.cinema.dto.reservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class TicketResponse {

    private UUID bookingReference;
    private String movieTitle;
    private String posterUrl;
    private LocalDate showDate;
    private LocalTime showTime;
    private List<Integer> seatNumbers;
    private BigDecimal totalAmount;
    private String status;
    private String rejectionReason;

    public TicketResponse(
            UUID bookingReference,
            String movieTitle,
            String posterUrl,
            LocalDate showDate,
            LocalTime showTime,
            List<Integer> seatNumbers,
            BigDecimal totalAmount,
            String status,
            String rejectionReason
    ) {
        this.bookingReference = bookingReference;
        this.movieTitle = movieTitle;
        this.posterUrl = posterUrl;
        this.showDate = showDate;
        this.showTime = showTime;
        this.seatNumbers = seatNumbers;
        this.totalAmount = totalAmount;
        this.status = status;
        this.rejectionReason = rejectionReason;
    }

    public UUID getBookingReference() {
        return bookingReference;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public LocalDate getShowDate() {
        return showDate;
    }

    public LocalTime getShowTime() {
        return showTime;
    }

    public List<Integer> getSeatNumbers() {
        return seatNumbers;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}