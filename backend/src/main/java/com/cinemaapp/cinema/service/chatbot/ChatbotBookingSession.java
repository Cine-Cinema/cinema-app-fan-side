package com.cinemaapp.cinema.service.chatbot;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ChatbotBookingSession {

    private String stage;
    private Long movieId;
    private Long showtimeId;
    private List<Integer> seatNumbers = new ArrayList<>();
    private BigDecimal totalAmount;

    public ChatbotBookingSession() {
        this.stage = "SELECTING_MOVIE";
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public Long getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Long showtimeId) {
        this.showtimeId = showtimeId;
    }

    public List<Integer> getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(List<Integer> seatNumbers) {
        this.seatNumbers = seatNumbers;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}