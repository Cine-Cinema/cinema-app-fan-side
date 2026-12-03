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
    private final ReservationSeatRepository reservationSeatRepository;

    public CinemaReservationResultService(
            ReservationRepository reservationRepository,
            ReservationSeatRepository reservationSeatRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
    }

    @Transactional
    public void processReservationResult(CinemaReservationResult result) {

        UUID reservationId = UUID.fromString(result.getReservationId());

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException(
                        "Reservation not found: " + reservationId
                ));

        reservation.setStatus(result.getStatus());

        if ("REJECTED".equals(result.getStatus())) {
            reservation.setRejectionReason(result.getReason());

            // Delete the seats associated with this rejected reservation
            reservationSeatRepository.deleteAll(
                    reservationSeatRepository.findByReservation_Id(reservationId)
            );
        }

        reservationRepository.save(reservation);

        System.out.println(
                "Reservation " + reservationId
                        + " updated to " + result.getStatus()
        );
    }
}