package com.cinemaapp.cinema.dto.reservation;

import java.math.BigDecimal;
import java.util.List;

public class CinemaReservationRequest {

    private String reservationId;
    private Long showtimeId;
    private Long customerId;
    private String customerName;
    private List<Integer> seatNumbers;
    private BigDecimal expectedPrice;

    public CinemaReservationRequest() {
    }

    public CinemaReservationRequest(
            String reservationId,
            Long showtimeId,
            Long customerId,
            String customerName,
            List<Integer> seatNumbers,
            BigDecimal expectedPrice) {

        this.reservationId = reservationId;
        this.showtimeId = showtimeId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.seatNumbers = seatNumbers;
        this.expectedPrice = expectedPrice;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Long getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Long showtimeId) {
        this.showtimeId = showtimeId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<Integer> getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(List<Integer> seatNumbers) {
        this.seatNumbers = seatNumbers;
    }

    public BigDecimal getExpectedPrice() {
        return expectedPrice;
    }

    public void setExpectedPrice(BigDecimal expectedPrice) {
        this.expectedPrice = expectedPrice;
    }
}