package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.reservation.MockReservationResponse;
import com.cinemaapp.cinema.dto.reservation.ReservationRequest;
import com.cinemaapp.cinema.dto.reservation.ReservationResponse;
import com.cinemaapp.cinema.dto.reservation.TicketResponse;

import com.cinemaapp.cinema.entity.Fan;
import com.cinemaapp.cinema.entity.Reservation;
import com.cinemaapp.cinema.entity.ReservationSeat;
import com.cinemaapp.cinema.entity.Showtime;
import com.cinemaapp.cinema.entity.Movie;

import com.cinemaapp.cinema.repository.FanRepository;
import com.cinemaapp.cinema.repository.ReservationRepository;
import com.cinemaapp.cinema.repository.ReservationSeatRepository;
import com.cinemaapp.cinema.repository.ShowtimeRepository;
import com.cinemaapp.cinema.repository.MovieRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cinemaapp.cinema.event.BookingConfirmationEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final FanRepository fanRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final MockCinemaService mockCinemaService;
    private final MovieRepository movieRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ReservationService(
            FanRepository fanRepository,
            ShowtimeRepository showtimeRepository,
            ReservationRepository reservationRepository,
            ReservationSeatRepository reservationSeatRepository,
            MockCinemaService mockCinemaService,
            MovieRepository movieRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.fanRepository = fanRepository;
        this.showtimeRepository = showtimeRepository;
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.mockCinemaService = mockCinemaService;
        this.movieRepository = movieRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ReservationResponse makeReservation(
            String email,
            ReservationRequest request
    ) {

        // 1. Identify the logged-in fan
        Fan fan = fanRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fan account not found."
                ));

        // 2. Retrieve the requested showtime
        Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Showtime not found."
                ));

        // 3. Validate the selected seats
        List<Integer> seatNumbers = request.getSeatNumbers();

        if (seatNumbers == null || seatNumbers.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select at least one seat."
            );
        }

        // Prevent duplicate seat numbers in the same request
        Set<Integer> uniqueSeats = new HashSet<>(seatNumbers);

        if (uniqueSeats.size() != seatNumbers.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate seat numbers are not allowed."
            );
        }

        // Check whether seat numbers are within the showtime's seat range
        for (Integer seatNumber : seatNumbers) {

            if (seatNumber == null ||
                    seatNumber < 1 ||
                    seatNumber > showtime.getTotalSeats()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid seat number: " + seatNumber
                );
            }
        }

        // 4. Calculate the total amount on the backend
        BigDecimal totalAmount = showtime.getPrice()
                .multiply(BigDecimal.valueOf(seatNumbers.size()));

        // 5. Ask the mock cinema service for its decision
        MockReservationResponse cinemaResponse =
                mockCinemaService.checkReservation();

        // 6. If rejected, save the rejected reservation
        if (!cinemaResponse.isAccepted()) {

            Reservation rejectedReservation = new Reservation(
                    fan,
                    showtime,
                    "REJECTED",
                    cinemaResponse.getMessage(),
                    BigDecimal.ZERO
            );

            Reservation savedReservation =
                    reservationRepository.save(rejectedReservation);

            return new ReservationResponse(
                    false,
                    cinemaResponse.getMessage(),
                    savedReservation.getId(),
                    showtime.getMovieId(),
                    showtime.getId(),
                    showtime.getShowDate(),
                    showtime.getShowTime(),
                    List.of(),
                    BigDecimal.ZERO
            );
        }

        // 7. Create and save the confirmed reservation
        Reservation reservation = new Reservation(
                fan,
                showtime,
                "CONFIRMED",
                null,
                totalAmount
        );

        Reservation savedReservation =
                reservationRepository.save(reservation);

        // 8. Save the selected seats
        List<ReservationSeat> reservationSeats = seatNumbers.stream()
                .map(seatNumber ->
                        new ReservationSeat(savedReservation, seatNumber)
                )
                .toList();

        reservationSeatRepository.saveAll(reservationSeats);

        // 9. Retrieve the movie details
        Movie movie = movieRepository.findById(showtime.getMovieId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Movie not found."
                ));

        // 10. Publish booking confirmation event
        String message = "Movio: Your booking for " + movie.getTitle()
                + " is confirmed! "
                + "Booking Reference: " + savedReservation.getId()
                + ". Date: " + showtime.getShowDate()
                + ". Time: " + showtime.getShowTime()
                + ". Seats: " + seatNumbers
                + ". Thank you for booking with Movio!";

        eventPublisher.publishEvent(
                new BookingConfirmationEvent(
                        fan.getPhone(),
                        message
                )
        );

        // 10. Return the successful reservation response
        return new ReservationResponse(
                true,
                "Your reservation was successful!",
                savedReservation.getId(),
                showtime.getMovieId(),
                showtime.getId(),
                showtime.getShowDate(),
                showtime.getShowTime(),
                seatNumbers,
                totalAmount
        );
    }

    // Retrieve all confirmed tickets belonging to the logged-in fan
    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets(String email) {

        // 1. Retrieve the fan's confirmed reservations
        List<Reservation> reservations =
                reservationRepository
                        .findByFanEmailAndStatusOrderByCreatedAtDesc(
                                email,
                                "CONFIRMED"
                        );

        // 2. Convert each reservation into a ticket response
        return reservations.stream()
                .map(reservation -> {

                    // Retrieve the showtime
                    Showtime showtime = reservation.getShowtime();

                    // Retrieve the movie using the showtime's movie ID
                    Movie movie = movieRepository.findById(showtime.getMovieId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Movie not found."
                            ));

                    // Retrieve the seats belonging to this reservation
                    List<Integer> seatNumbers =
                            reservationSeatRepository
                                    .findByReservation_Id(reservation.getId())
                                    .stream()
                                    .map(ReservationSeat::getSeatNumber)
                                    .collect(Collectors.toList());

                    // Create the ticket response
                    return new TicketResponse(
                            reservation.getId(),
                            movie.getTitle(),
                            movie.getPosterUrl(),
                            showtime.getShowDate(),
                            showtime.getShowTime(),
                            seatNumbers,
                            reservation.getTotalAmount(),
                            reservation.getStatus()
                    );

                })
                .collect(Collectors.toList());
    }

    // Retrieve reserved seats for a particular showtime
    public List<Integer> getReservedSeats(Long showtimeId) {

        if (!showtimeRepository.existsById(showtimeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Showtime not found."
            );
        }

        return reservationSeatRepository
                .findReservedSeatsByShowtimeId(showtimeId);
    }
}