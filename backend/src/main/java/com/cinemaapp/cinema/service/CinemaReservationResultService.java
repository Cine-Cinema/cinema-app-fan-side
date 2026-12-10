package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.reservation.CinemaReservationResult;
import com.cinemaapp.cinema.entity.Reservation;
import com.cinemaapp.cinema.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cinemaapp.cinema.repository.ReservationSeatRepository;

import java.util.UUID;

// This updates the reservation status in the database.
@Service
public class CinemaReservationResultService {

    private final ReservationRepository reservationRepository;

    public CinemaReservationResultService(
            ReservationRepository reservationRepository
    ) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public void processReservationResult(CinemaReservationResult result) {

        UUID reservationId = UUID.fromString(result.getReservationId());

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException(
                        "Reservation not found: " + reservationId
                ));

        // Do not overwrite a completed reservation
        if ("COMPLETED".equals(reservation.getStatus())) {
            System.out.println(
                    "Reservation " + reservationId
                            + " is already COMPLETED. Ignoring incoming result."
            );
            return;
        }

        reservation.setStatus(result.getStatus());

        if ("REJECTED".equals(result.getStatus())) {
            reservation.setRejectionReason(result.getReason());
        }

        reservationRepository.save(reservation);

        System.out.println(
                "Reservation " + reservationId
                        + " updated to " + result.getStatus()
        );
    }
}