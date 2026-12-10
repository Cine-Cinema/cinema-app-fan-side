package com.cinemaapp.cinema.service.chatbot;

import com.cinemaapp.cinema.dto.ChatbotMovieContext;
import com.cinemaapp.cinema.dto.ChatbotResponse;
import com.cinemaapp.cinema.dto.reservation.ReservationRequest;
import com.cinemaapp.cinema.dto.reservation.ReservationResponse;
import com.cinemaapp.cinema.entity.Showtime;
import com.cinemaapp.cinema.repository.ShowtimeRepository;
import com.cinemaapp.cinema.service.MovieService;
import com.cinemaapp.cinema.service.ReservationService;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatbotBookingService {

    private final MovieService movieService;
    private final ChatbotBookingSessionService sessionService;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationService reservationService;

    public ChatbotBookingService(
            MovieService movieService,
            ChatbotBookingSessionService sessionService,
            ShowtimeRepository showtimeRepository,
            ReservationService reservationService
    ) {
        this.movieService = movieService;
        this.sessionService = sessionService;
        this.showtimeRepository = showtimeRepository;
        this.reservationService = reservationService;
    }

    public void clearSession(String fanEmail) {
        sessionService.clearSession(fanEmail);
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
        if (text.equals("cancel") || text.equals("cancel_booking")) {

            sessionService.clearSession(fanEmail);

            return new ChatbotResponse(
                    "TEXT",
                    "Your booking process has been cancelled.",
                    Map.of()
            );
        }

        // STEP 1: Movie selection.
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

                    session.setMovieId(movieId);
                    session.setStage("SELECTING_SHOWTIME");

                    return showtimeOptions(selectedMovie);

                } catch (NumberFormatException e) {
                    return movieOptions(movies);
                }
            }

            return movieOptions(movies);
        }

        // STEP 2: Showtime selection.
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
                    session.setSeatNumbers(new ArrayList<>());
                    session.setStage("SELECTING_SEATS");

                    return seatOptions(showtimeId, session);

                } catch (NumberFormatException e) {
                    return showtimeOptions(selectedMovie);
                }
            }

            return showtimeOptions(selectedMovie);
        }

        // STEP 3: Seat selection.
        if (session.getStage().equals("SELECTING_SEATS")) {

            if (text.startsWith("select_seat:")) {

                try {

                    Integer seatNumber = Integer.parseInt(
                            text.substring("select_seat:".length())
                    );

                    Showtime showtime = showtimeRepository
                            .findById(session.getShowtimeId())
                            .orElse(null);

                    if (showtime == null
                            || !Boolean.TRUE.equals(showtime.getActive())) {

                        sessionService.clearSession(fanEmail);

                        return new ChatbotResponse(
                                "TEXT",
                                "Sorry, this showtime is no longer available.",
                                Map.of()
                        );
                    }

                    // Validate seat number.
                    if (seatNumber < 1
                            || seatNumber > showtime.getTotalSeats()) {
                        return seatOptions(session.getShowtimeId(), session);
                    }

                    // Check current reserved seats.
                    List<Integer> reservedSeats =
                            reservationService.getReservedSeats(
                                    session.getShowtimeId()
                            );

                    if (reservedSeats.contains(seatNumber)) {
                        return seatOptions(session.getShowtimeId(), session);
                    }

                    // Toggle selected seat.
                    List<Integer> selectedSeats = session.getSeatNumbers();

                    if (selectedSeats.contains(seatNumber)) {
                        selectedSeats.remove(seatNumber);
                    } else {
                        selectedSeats.add(seatNumber);
                    }

                    session.setSeatNumbers(selectedSeats);

                    return seatOptions(session.getShowtimeId(), session);

                } catch (NumberFormatException e) {
                    return seatOptions(session.getShowtimeId(), session);
                }
            }

            // Continue to booking confirmation.
            if (text.equals("done") || text.equals("continue")) {

                if (session.getSeatNumbers().isEmpty()) {

                    return seatOptions(session.getShowtimeId(), session);
                }

                Showtime showtime = showtimeRepository
                        .findById(session.getShowtimeId())
                        .orElse(null);

                if (showtime == null
                        || !Boolean.TRUE.equals(showtime.getActive())) {

                    sessionService.clearSession(fanEmail);

                    return new ChatbotResponse(
                            "TEXT",
                            "Sorry, this showtime is no longer available.",
                            Map.of()
                    );
                }

                BigDecimal totalAmount = showtime.getPrice()
                        .multiply(BigDecimal.valueOf(
                                session.getSeatNumbers().size()
                        ));

                session.setTotalAmount(totalAmount);
                session.setStage("CONFIRMING_BOOKING");

                return confirmationOptions(session, showtime);
            }

            return seatOptions(session.getShowtimeId(), session);
        }

        // STEP 4: Booking confirmation.
        if (session.getStage().equals("CONFIRMING_BOOKING")) {

            if (text.equals("confirm_booking")) {

                ReservationRequest request = new ReservationRequest();

                request.setShowtimeId(session.getShowtimeId());
                request.setSeatNumbers(
                        new ArrayList<>(session.getSeatNumbers())
                );

                try {

                    ReservationResponse result =
                            reservationService.makeReservation(
                                    fanEmail,
                                    request
                            );

                    Map<String, Object> data = new HashMap<>();

                    data.put("status", result.getStatus());
                    data.put("bookingReference",
                            result.getBookingReference() != null
                                    ? result.getBookingReference().toString()
                                    : "");
                    data.put("seatNumbers", result.getSeatNumbers());
                    data.put("totalAmount", result.getTotalAmount());

                    sessionService.clearSession(fanEmail);

                    return new ChatbotResponse(
                            "BOOKING_RESULT",
                            result.getMessage(),
                            data
                    );

                } catch (Exception e) {

                    return new ChatbotResponse(
                            "TEXT",
                            "Unable to submit your booking. "
                                    + "Please try again.",
                            Map.of()
                    );
                }
            }

            if (text.equals("change_seats")) {

                session.setStage("SELECTING_SEATS");

                return seatOptions(session.getShowtimeId(), session);
            }

            return new ChatbotResponse(
                    "CONFIRMATION",
                    "Would you like to confirm this booking?",
                    Map.of(
                            "options",
                            List.of(
                                    Map.of(
                                            "id", "confirm_booking",
                                            "label", "Confirm Booking"
                                    ),
                                    Map.of(
                                            "id", "change_seats",
                                            "label", "Change Seats"
                                    ),
                                    Map.of(
                                            "id", "cancel_booking",
                                            "label", "Cancel Booking"
                                    )
                            )
                    )
            );
        }

        return new ChatbotResponse(
                "TEXT",
                "Let's continue with your booking. "
                        + "You can type **cancel** to stop.",
                Map.of()
        );
    }

    // Movie selection options.
    private ChatbotResponse movieOptions(
            List<ChatbotMovieContext> movies
    ) {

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

    // Showtime selection options.
    private ChatbotResponse showtimeOptions(
            ChatbotMovieContext movie
    ) {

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

    // Seat map response.
    private ChatbotResponse seatOptions(
            Long showtimeId,
            ChatbotBookingSession session
    ) {

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow();

        List<Integer> reservedSeats =
                reservationService.getReservedSeats(showtimeId);

        BigDecimal totalAmount = showtime.getPrice()
                .multiply(BigDecimal.valueOf(
                        session.getSeatNumbers().size()
                ));

        session.setTotalAmount(totalAmount);

        Map<String, Object> data = new HashMap<>();

        data.put("totalSeats", showtime.getTotalSeats());
        data.put("seatsPerRow", showtime.getSeatsPerRow());
        data.put("reservedSeats", reservedSeats);
        data.put("selectedSeats", session.getSeatNumbers());
        data.put("price", showtime.getPrice());
        data.put("totalAmount", totalAmount);

        return new ChatbotResponse(
                "SEATS",
                "Select your seats. You can select multiple seats. "
                        + "Press **Done** when you have finished.",
                data
        );
    }

    // Booking confirmation response.
    private ChatbotResponse confirmationOptions(
            ChatbotBookingSession session,
            Showtime showtime
    ) {

        Map<String, Object> data = new HashMap<>();

        data.put("seatNumbers", session.getSeatNumbers());
        data.put("price", showtime.getPrice());
        data.put("totalAmount", session.getTotalAmount());

        data.put(
                "options",
                List.of(
                        Map.of(
                                "id", "confirm_booking",
                                "label", "Confirm Booking"
                        ),
                        Map.of(
                                "id", "change_seats",
                                "label", "Change Seats"
                        ),
                        Map.of(
                                "id", "cancel_booking",
                                "label", "Cancel Booking"
                        )
                )
        );

        return new ChatbotResponse(
                "CONFIRMATION",
                "Please review your booking before confirming.",
                data
        );
    }
}