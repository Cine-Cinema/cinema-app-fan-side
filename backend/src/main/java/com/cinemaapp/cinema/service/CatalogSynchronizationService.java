package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Movie;
import com.cinemaapp.cinema.entity.Showtime;

import com.cinemaapp.cinema.grpc.generated.ShowtimeSnapshot;

import com.cinemaapp.cinema.repository.MovieRepository;
import com.cinemaapp.cinema.repository.ShowtimeRepository;

import com.cinemaapp.cinema.dto.catalog.CatalogSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CatalogSynchronizationService {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    public CatalogSynchronizationService(
            MovieRepository movieRepository,
            ShowtimeRepository showtimeRepository
    ) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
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
        }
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
        Showtime showtime = showtimeRepository.findById(snapshot.getShowtimeId())
                .orElseGet(Showtime::new);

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
    }
}