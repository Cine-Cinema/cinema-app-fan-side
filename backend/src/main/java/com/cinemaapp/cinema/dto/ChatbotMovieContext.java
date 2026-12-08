package com.cinemaapp.cinema.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ChatbotMovieContext {

    private Long movieId;
    private String title;
    private String description;
    private List<ChatbotShowtimeContext> showtimes;

    public ChatbotMovieContext(
            Long movieId,
            String title,
            String description,
            List<ChatbotShowtimeContext> showtimes
    ) {
        this.movieId = movieId;
        this.title = title;
        this.description = description;
        this.showtimes = showtimes;
    }

    public Long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<ChatbotShowtimeContext> getShowtimes() {
        return showtimes;
    }

    public static class ChatbotShowtimeContext {

        private Long showtimeId;
        private LocalDate showDate;
        private LocalTime showTime;
        private BigDecimal price;

        public ChatbotShowtimeContext(
                Long showtimeId,
                LocalDate showDate,
                LocalTime showTime,
                BigDecimal price
        ) {
            this.showtimeId = showtimeId;
            this.showDate = showDate;
            this.showTime = showTime;
            this.price = price;
        }

        public Long getShowtimeId() {
            return showtimeId;
        }

        public LocalDate getShowDate() {
            return showDate;
        }

        public LocalTime getShowTime() {
            return showTime;
        }

        public BigDecimal getPrice() {
            return price;
        }
    }
}