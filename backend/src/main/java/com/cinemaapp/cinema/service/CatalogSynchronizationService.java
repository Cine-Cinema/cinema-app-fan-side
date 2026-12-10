package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Movie;
import com.cinemaapp.cinema.entity.Showtime;
import com.cinemaapp.cinema.grpc.generated.ShowtimeSnapshot;
import com.cinemaapp.cinema.repository.MovieRepository;
import com.cinemaapp.cinema.repository.ShowtimeRepository;
import com.cinemaapp.cinema.dto.catalog.CatalogSnapshot;
import com.cinemaapp.cinema.entity.Reservation;
import com.cinemaapp.cinema.repository.ReservationRepository;
import com.cinemaapp.cinema.event.BookingConfirmationEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Service
public class CatalogSynchronizationService {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationRepository reservationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CatalogSynchronizationService(
            MovieRepository movieRepository,
            ShowtimeRepository showtimeRepository,
            ReservationRepository reservationRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
        this.reservationRepository = reservationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void synchronizeCatalog(List<ShowtimeSnapshot> snapshots) {

        for (ShowtimeSnapshot snapshot : snapshots) {

            // STEP 1: Find the movie using the cinema-side movie ID.
            Movie movie = movieRepository.findByCinemaMovieId(
                    snapshot.getMovieId()
            );

            // If the movie does not exist, create a new one.
            if (movie == null) {
                movie = new Movie();
            }

            // STEP 2: Update the movie information.
            movie.setCinemaMovieId(snapshot.getMovieId());
            movie.setTitle(snapshot.getTitle());
            movie.setDurationMinutes(snapshot.getDurationMinutes());

            movie.setDescription(
                    snapshot.hasDescription()
                            ? snapshot.getDescription()
                            : null
            );

            movie.setPosterUrl(
                    snapshot.hasPosterUrl()
                            ? snapshot.getPosterUrl()
                            : null
            );

            // Save the movie and get its fan-side database ID.
            movie = movieRepository.save(movie);

            // STEP 3: Find the showtime using the cinema-side showtime ID.
            Showtime showtime = showtimeRepository
                    .findById(snapshot.getShowtimeId())
                    .orElseGet(Showtime::new);

            // STEP 4: Set the cinema-side showtime ID as our primary key.
            showtime.setId(snapshot.getShowtimeId());

            // STEP 5: Set the fan-side movie ID as the foreign key.
            showtime.setMovieId(movie.getId());

            // STEP 6: Update the showtime information.
            showtime.setShowDate(
                    LocalDate.parse(snapshot.getShowDate())
            );

            showtime.setShowTime(
                    LocalTime.parse(snapshot.getShowTime())
            );

            showtime.setPrice(
                    new BigDecimal(snapshot.getPrice())
            );

            showtime.setTotalSeats(snapshot.getTotalSeats());
            showtime.setSeatsPerRow(snapshot.getSeatsPerRow());
            showtime.setActive(snapshot.getActive());

            // Save the showtime.
            showtimeRepository.save(showtime);

            // Check whether the showtime is still running or upcoming.
            LocalDateTime showtimeStart = LocalDateTime.of(
                    showtime.getShowDate(),
                    showtime.getShowTime()
            );

            LocalDateTime showtimeEnd = showtimeStart.plusMinutes(
                    movie.getDurationMinutes()
            );

            // Make the movie visible if it has an active,
            // running or upcoming showtime.
            if (Boolean.TRUE.equals(showtime.getActive())
                    && showtimeEnd.isAfter(LocalDateTime.now())) {

                movie.setVisible(true);
                movieRepository.save(movie);
            }
        }
    }

    // Synchronize only new movies and showtimes received through gRPC
    @Transactional
    public int synchronizeNewCatalog(List<ShowtimeSnapshot> snapshots) {

        int newShowtimesAdded = 0;

        for (ShowtimeSnapshot snapshot : snapshots) {

            // STEP 1: Check whether this showtime already exists.
            Optional<Showtime> existingShowtime =
                    showtimeRepository.findById(snapshot.getShowtimeId());

            // If it exists, do not change any of its information.
            if (existingShowtime.isPresent()) {
                continue;
            }

            // STEP 2: Find the movie using its cinema-side ID.
            Movie movie = movieRepository.findByCinemaMovieId(
                    snapshot.getMovieId()
            );

            // STEP 3: Create the movie only if it does not exist.
            if (movie == null) {

                movie = new Movie();

                movie.setCinemaMovieId(snapshot.getMovieId());
                movie.setTitle(snapshot.getTitle());
                movie.setDurationMinutes(snapshot.getDurationMinutes());

                movie.setDescription(
                        snapshot.hasDescription()
                                ? snapshot.getDescription()
                                : null
                );

                movie.setPosterUrl(
                        snapshot.hasPosterUrl()
                                ? snapshot.getPosterUrl()
                                : null
                );

                movie.setVisible(true);

                movie = movieRepository.save(movie);
            }

            // STEP 4: Create the new showtime.
            Showtime showtime = new Showtime();

            // Keep the cinema-side showtime ID as the primary key.
            showtime.setId(snapshot.getShowtimeId());

            // Connect the showtime to the fan-side movie ID.
            showtime.setMovieId(movie.getId());

            showtime.setShowDate(
                    LocalDate.parse(snapshot.getShowDate())
            );

            showtime.setShowTime(
                    LocalTime.parse(snapshot.getShowTime())
            );

            showtime.setPrice(
                    new BigDecimal(snapshot.getPrice())
            );

            showtime.setTotalSeats(snapshot.getTotalSeats());
            showtime.setSeatsPerRow(snapshot.getSeatsPerRow());
            showtime.setActive(snapshot.getActive());

            // STEP 5: Save the new showtime.
            showtimeRepository.save(showtime);

            newShowtimesAdded++;
        }

        return newShowtimesAdded;
    }

    // Connect Kafka messages to PostgreSQL
    @Transactional
    public void synchronizeCatalog(CatalogSnapshot snapshot) {

        // Find the movie using its cinema-side ID
        Movie movie = movieRepository.findByCinemaMovieId(snapshot.getMovieId());

        if (movie == null) {
            movie = new Movie();
        }

        // Update movie information
        movie.setCinemaMovieId(snapshot.getMovieId());
        movie.setTitle(snapshot.getTitle());
        movie.setDurationMinutes(snapshot.getDurationMinutes());
        movie.setDescription(snapshot.getDescription());
        movie.setPosterUrl(snapshot.getPosterUrl());

        movie = movieRepository.save(movie);

        // Find the showtime using the cinema-side showtime ID
        Optional<Showtime> existingShowtime =
                showtimeRepository.findById(snapshot.getShowtimeId());

        // Check whether this showtime already exists
        boolean showtimeAlreadyExists = existingShowtime.isPresent();

        // Get its previous active status
        boolean wasActive = existingShowtime
                .map(showtime -> Boolean.TRUE.equals(showtime.getActive()))
                .orElse(false);

        // Get the existing showtime, or create a new one
        Showtime showtime = existingShowtime.orElseGet(Showtime::new);

        // Check whether an existing active showtime has become inactive
        boolean showtimeCancelled =
                showtimeAlreadyExists
                        && wasActive
                        && !Boolean.TRUE.equals(snapshot.getActive());

        // Keep the cinema-side showtime ID as the primary key
        showtime.setId(snapshot.getShowtimeId());

        // Use the fan-side movie ID for the relationship
        showtime.setMovieId(movie.getId());

        showtime.setShowDate(LocalDate.parse(snapshot.getShowDate()));
        showtime.setShowTime(LocalTime.parse(snapshot.getShowTime()));
        showtime.setPrice(snapshot.getPrice());
        showtime.setTotalSeats(snapshot.getTotalSeats());
        showtime.setSeatsPerRow(snapshot.getSeatsPerRow());
        showtime.setActive(Boolean.TRUE.equals(snapshot.getActive()));

        showtimeRepository.save(showtime);

        // Handle cancellation only if the movie has not started yet.
        LocalDateTime showtimeStart = LocalDateTime.of(
                showtime.getShowDate(),
                showtime.getShowTime()
        );

        System.out.println("===== SHOWTIME CANCELLATION DEBUG =====");
        System.out.println("Movie: " + movie.getTitle());
        System.out.println("Showtime start: " + showtimeStart);
        System.out.println("Current backend time: " + LocalDateTime.now());
        System.out.println("Showtime cancelled: " + showtimeCancelled);
        System.out.println("=======================================");

        if (showtimeCancelled
                && LocalDateTime.now().isBefore(showtimeStart)) {

            // Find all confirmed reservations for this showtime
            List<Reservation> reservations =
                    reservationRepository.findByShowtime_IdAndStatus(
                            showtime.getId(),
                            "CONFIRMED"
                    );

            // Reject each affected reservation
            for (Reservation reservation : reservations) {

                reservation.setStatus("REJECTED");

                reservation.setRejectionReason(
                        "This movie showtime has been cancelled by the cinema."
                );

                // Save the updated reservation
                reservationRepository.save(reservation);

                // Prepare the cancellation SMS
                String message = "Movio: Your reservation for "
                        + movie.getTitle()
                        + " on " + showtime.getShowDate()
                        + " at " + showtime.getShowTime()
                        + " has been cancelled by the cinema. "
                        + "Your booking reference is "
                        + reservation.getId() + ".";

                // Publish an SMS notification event
                eventPublisher.publishEvent(
                        new BookingConfirmationEvent(
                                reservation.getFan().getPhone(),
                                message
                        )
                );
            }
        }
    }
}