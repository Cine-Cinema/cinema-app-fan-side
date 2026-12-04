package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Movie;
import com.cinemaapp.cinema.entity.Showtime;
import com.cinemaapp.cinema.repository.MovieRepository;
import com.cinemaapp.cinema.repository.ShowtimeRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MovieVisibilityScheduler {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    public MovieVisibilityScheduler(
            MovieRepository movieRepository,
            ShowtimeRepository showtimeRepository
    ) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
    }

    // Check movie visibility every 60 seconds
    @Scheduled(fixedRate = 60000)
    public void updateMovieVisibility() {

        // Get the current date and time
        LocalDateTime now = LocalDateTime.now();

        // Get all movies
        List<Movie> movies = movieRepository.findAll();

        // Check each movie
        for (Movie movie : movies) {

            // Get all active showtimes for this movie
            List<Showtime> showtimes =
                    showtimeRepository
                            .findByMovieIdAndActiveTrueOrderByShowDateAscShowTimeAsc(
                                    movie.getId()
                            );

            // Assume there are no upcoming or running showtimes
            boolean hasValidShowtime = false;       // Tells us whether at least one showtime is still running or upcoming

            // Check each active showtime
            for (Showtime showtime : showtimes) {

                // Calculate the showtime starting date and time
                LocalDateTime showtimeStart = LocalDateTime.of(
                        showtime.getShowDate(),
                        showtime.getShowTime()
                );

                // Calculate the showtime ending date and time
                LocalDateTime showtimeEnd = showtimeStart.plusMinutes(
                        movie.getDurationMinutes()
                );

                // Check whether the showtime is still running or upcoming
                if (showtimeEnd.isAfter(now)) {

                    hasValidShowtime = true;
                    break;
                }
            }

            // Update movie visibility if necessary
            if (!Boolean.valueOf(hasValidShowtime).equals(movie.getVisible())) {

                movie.setVisible(hasValidShowtime);
                movieRepository.save(movie);
            }
        }
    }
}