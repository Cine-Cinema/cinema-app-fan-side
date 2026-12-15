package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.reservation.CinemaReservationResult;
import com.cinemaapp.cinema.entity.Movie;
import com.cinemaapp.cinema.entity.Reservation;
import com.cinemaapp.cinema.entity.ReservationSeat;
import com.cinemaapp.cinema.event.BookingConfirmationEvent;
import com.cinemaapp.cinema.repository.MovieRepository;
import com.cinemaapp.cinema.repository.ReservationRepository;
import com.cinemaapp.cinema.repository.ReservationSeatRepository;
import com.cinemaapp.cinema.event.BookingEmailEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CinemaReservationResultService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final MovieRepository movieRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CinemaReservationResultService(
            ReservationRepository reservationRepository,
            ReservationSeatRepository reservationSeatRepository,
            MovieRepository movieRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.movieRepository = movieRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void processReservationResult(CinemaReservationResult result) {

        UUID reservationId = UUID.fromString(result.getReservationId());

        // Find the reservation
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

        // Check whether the showtime has already started
        LocalDateTime now = LocalDateTime.now(
                ZoneId.of("Asia/Colombo")
        );

        LocalDateTime showtimeStart = LocalDateTime.of(
                reservation.getShowtime().getShowDate(),
                reservation.getShowtime().getShowTime()
        );

        // A rejection received after the showtime starts
        // should not overwrite the reservation as REJECTED
        if ("REJECTED".equals(result.getStatus())
                && !showtimeStart.isAfter(now)) {

            reservation.setStatus("COMPLETED");
            reservation.setRejectionReason(null);

            reservationRepository.save(reservation);

            System.out.println(
                    "Reservation " + reservationId
                            + " updated to COMPLETED because the showtime has started."
            );

            return;
        }

        String previousStatus = reservation.getStatus();

        // Update reservation status
        reservation.setStatus(result.getStatus());

        if ("REJECTED".equals(result.getStatus())) {
            reservation.setRejectionReason(result.getReason());
        } else {
            reservation.setRejectionReason(null);
        }

        reservationRepository.save(reservation);

        System.out.println(
                "Reservation " + reservationId
                        + " updated to " + result.getStatus()
        );

        // Send SMS only when the status changes
        if (("CONFIRMED".equals(result.getStatus())
                && !"CONFIRMED".equals(previousStatus))
                || ("REJECTED".equals(result.getStatus())
                && !"REJECTED".equals(previousStatus))) {

            // Find movie details
            Movie movie = movieRepository.findById(
                    reservation.getShowtime().getMovieId()
            ).orElseThrow(() -> new RuntimeException("Movie not found"));

            // Confirmation email
            if ("CONFIRMED".equals(result.getStatus())
                    && !"CONFIRMED".equals(previousStatus)) {

                eventPublisher.publishEvent(
                        new BookingEmailEvent(
                                reservation.getFan().getEmail(),
                                movie.getTitle(),
                                reservation.getShowtime().getShowDate(),
                                reservation.getShowtime().getShowTime(),
                                reservation.getId()
                        )
                );
            }

            // Get selected seats
            List<ReservationSeat> reservationSeats =
                    reservationSeatRepository.findByReservation_Id(reservationId);

            String seatNumbers = reservationSeats.stream()
                    .map(seat -> String.valueOf(seat.getSeatNumber()))
                    .collect(Collectors.joining(", "));

            String message;

            // CONFIRMED reservation SMS
            if ("CONFIRMED".equals(result.getStatus())) {

                message = "Movio: Your reservation for "
                        + movie.getTitle()
                        + " on " + reservation.getShowtime().getShowDate()
                        + " at " + reservation.getShowtime().getShowTime()
                        + " is confirmed. Seats: " + seatNumbers
                        + ". Your booking reference is "
                        + reservation.getId() + ".";

            } else {

                // REJECTED reservation SMS
                String reason = result.getReason();

                if (reason == null || reason.isBlank()) {
                    reason = "Your reservation could not be confirmed.";
                }

                message = "Movio: Your reservation for "
                        + movie.getTitle()
                        + " on " + reservation.getShowtime().getShowDate()
                        + " at " + reservation.getShowtime().getShowTime()
                        + " has been cancelled by the cinema. "
                        + "Reason: " + reason
                        + " Your booking reference is "
                        + reservation.getId() + ".";
            }

            // Publish SMS event
            eventPublisher.publishEvent(
                    new BookingConfirmationEvent(
                            reservation.getFan().getPhone(),
                            message
                    )
            );

            System.out.println(
                    "SMS event published for reservation: " + reservationId
            );
        }
    }
}
