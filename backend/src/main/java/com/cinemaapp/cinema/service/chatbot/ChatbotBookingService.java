package com.cinemaapp.cinema.service.chatbot;

import com.cinemaapp.cinema.dto.ChatbotMovieContext;
import com.cinemaapp.cinema.dto.ChatbotResponse;
import com.cinemaapp.cinema.service.MovieService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatbotBookingService {

    private final MovieService movieService;
    private final ChatbotBookingSessionService sessionService;

    public void clearSession(String fanEmail) {
        sessionService.clearSession(fanEmail);
    }

    public ChatbotBookingService(
            MovieService movieService,
            ChatbotBookingSessionService sessionService
    ) {
        this.movieService = movieService;
        this.sessionService = sessionService;
    }

    public ChatbotResponse handleMessage(String fanEmail, String message) {

        String text = message.toLowerCase().trim();
        ChatbotBookingSession session = sessionService.getSession(fanEmail);

        // Start a booking session.
        if (session == null) {
            if (!text.contains("book")
                    && !text.contains("reserve")
                    && !text.contains("buy ticket")) {
                return null;
            }
            session = sessionService.getOrCreateSession(fanEmail);
        }

        // Cancel booking.
        if (text.equals("cancel")) {
            sessionService.clearSession(fanEmail);

            return new ChatbotResponse(
                    "TEXT",
                    "Your booking process has been cancelled.",
                    Map.of()
            );
        }

        // STEP 1: Display movie selection buttons.
        if (session.getStage().equals("SELECTING_MOVIE")) {
            List<ChatbotMovieContext> movies =
                    movieService.getMoviesForChatbot();
            if (movies.isEmpty()) {
                sessionService.clearSession(fanEmail);

                return new ChatbotResponse(
                        "TEXT",
                        "Sorry, there are currently no movies available.",
                        Map.of()
                );
            }

            // Check whether the fan selected a movie button.
            if (text.startsWith("select_movie:")) {
                try {
                    Long movieId = Long.parseLong(
                            text.substring("select_movie:".length())
                    );

                    ChatbotMovieContext selectedMovie = movies.stream()
                            .filter(movie ->
                                    movie.getMovieId().equals(movieId))
                            .findFirst()
                            .orElse(null);

                    if (selectedMovie == null) {
                        return movieOptions(movies);
                    }

                    session.setMovieId(selectedMovie.getMovieId());
                    session.setStage("SELECTING_SHOWTIME");

                    return showtimeOptions(selectedMovie);

                } catch (NumberFormatException e) {
                    return movieOptions(movies);
                }
            }
            return movieOptions(movies);
        }

        // STEP 2: Display showtime selection buttons.
        if (session.getStage().equals("SELECTING_SHOWTIME")) {
            List<ChatbotMovieContext> movies =
                    movieService.getMoviesForChatbot();

            Long selectedMovieId = session.getMovieId();

            ChatbotMovieContext selectedMovie = movies.stream()
                    .filter(movie ->
                            movie.getMovieId().equals(selectedMovieId))
                    .findFirst()
                    .orElse(null);

            if (selectedMovie == null) {
                sessionService.clearSession(fanEmail);

                return new ChatbotResponse(
                        "TEXT",
                        "Sorry, this movie is no longer available.",
                        Map.of()
                );
            }

            if (text.startsWith("select_showtime:")) {
                try {
                    Long showtimeId = Long.parseLong(
                            text.substring("select_showtime:".length())
                    );

                    var selectedShowtime = selectedMovie.getShowtimes()
                            .stream()
                            .filter(showtime ->
                                    showtime.getShowtimeId().equals(showtimeId))
                            .findFirst()
                            .orElse(null);

                    if (selectedShowtime == null) {
                        return showtimeOptions(selectedMovie);
                    }

                    session.setShowtimeId(showtimeId);
                    session.setStage("SELECTING_SEATS");

                    return new ChatbotResponse(
                            "TEXT",
                            "You selected the showtime on **"
                                    + selectedShowtime.getShowDate()
                                    + " at "
                                    + selectedShowtime.getShowTime()
                                    + "**.\n\nNext, let's select your seats.",
                            Map.of()
                    );

                } catch (NumberFormatException e) {
                    return showtimeOptions(selectedMovie);
                }
            }

            return showtimeOptions(selectedMovie);
        }

        return new ChatbotResponse(
                "TEXT",
                "Let's continue with your booking. You can type **cancel** to stop.",
                Map.of()
        );
    }

    // Creates the movie selection response.
    private ChatbotResponse movieOptions(List<ChatbotMovieContext> movies) {
        List<Map<String, Object>> options = new ArrayList<>();

        for (ChatbotMovieContext movie : movies) {
            Map<String, Object> option = new HashMap<>();

            option.put("id", movie.getMovieId());
            option.put("label", movie.getTitle());

            options.add(option);
        }

        return new ChatbotResponse(
                "MOVIES",
                "Which movie would you like to book?",
                Map.of("options", options)
        );
    }

    // Creates the showtime selection response.
    private ChatbotResponse showtimeOptions(ChatbotMovieContext movie) {
        List<Map<String, Object>> options = new ArrayList<>();

        for (var showtime : movie.getShowtimes()) {
            Map<String, Object> option = new HashMap<>();

            option.put("id", showtime.getShowtimeId());
            option.put(
                    "label",
                    showtime.getShowDate() + " at " + showtime.getShowTime()
            );
            option.put("price", showtime.getPrice());

            options.add(option);
        }

        return new ChatbotResponse(
                "SHOWTIMES",
                "You selected **" + movie.getTitle()
                        + "**. Please choose a showtime:",
                Map.of("options", options)
        );
    }
}