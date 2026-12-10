package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Reservation;
import com.cinemaapp.cinema.repository.ReservationRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Component
public class ReservationStatusScheduler {

    private final ReservationRepository reservationRepository;

    public ReservationStatusScheduler(
            ReservationRepository reservationRepository
    ) {
        this.reservationRepository = reservationRepository;
    }

    // Check reservation statuses every minute
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void updateCompletedReservations() {

        LocalDateTime now = LocalDateTime.now(
                ZoneId.of("Asia/Colombo")
        );
        System.out.println("Reservation status scheduler executed at: " + now);

        // Get all confirmed reservations
        List<Reservation> reservations =
                reservationRepository.findByStatus("CONFIRMED");

        for (Reservation reservation : reservations) {

            LocalDate showDate =
                    reservation.getShowtime().getShowDate();

            LocalTime showTime =
                    reservation.getShowtime().getShowTime();

            LocalDateTime showtimeStart =
                    LocalDateTime.of(showDate, showTime);

            System.out.println(
                    "Reservation status scheduler running. Confirmed reservations found: "
                            + reservations.size()
            );

            // Mark the reservation as completed when the movie starts
            if (!showtimeStart.isAfter(now)) {
                reservation.setStatus("COMPLETED");
                reservationRepository.save(reservation);
                System.out.println(
                        "Reservation " + reservation.getId()
                                + " updated to COMPLETED"
                );
            }

            System.out.println("Showtime start: " + showtimeStart);
            System.out.println("Current backend time: " + now);
        }
    }
}