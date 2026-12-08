package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.ChatbotMovieContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GroqChatService {

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.model}")
    private String model;

    private final RestClient restClient;
    private final MovieService movieService;

    public GroqChatService(MovieService movieService) {
        this.restClient = RestClient.builder().build();
        this.movieService = movieService;
    }

    // Get movie information from the database
    private String getMovieContext() {

        List<ChatbotMovieContext> movies =
                movieService.getMoviesForChatbot();

        if (movies.isEmpty()) {
            return "There are currently no visible movies in the database.";
        }

        StringBuilder context = new StringBuilder();

        for (ChatbotMovieContext movie : movies) {
            context.append("\nMovie: ")
                    .append(movie.getTitle());

            context.append("\nDescription: ")
                    .append(movie.getDescription());

            if (movie.getShowtimes() == null ||
                    movie.getShowtimes().isEmpty()) {

                context.append("\nUpcoming showtimes: None");

            } else {

                context.append("\nUpcoming showtimes:");
                for (ChatbotMovieContext.ChatbotShowtimeContext showtime
                        : movie.getShowtimes()) {

                    context.append("\n- Date: ")
                            .append(showtime.getShowDate());

                    context.append(", Time: ")
                            .append(showtime.getShowTime());

                    context.append(", Ticket price: ")
                            .append(showtime.getPrice());

                    context.append(", Showtime ID: ")
                            .append(showtime.getShowtimeId());
                }
            }
            context.append("\n");
        }
        return context.toString();
    }

    // Send a user message to Groq
    public String sendMessage(String userMessage) {

        // Get the latest movie information from the database
        String movieContext = getMovieContext();

        // Prepare the message for Groq
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(

                        // System instructions
                        Map.of(
                                "role", "system",
                                "content", """
                                You are Movio Assistant, the official AI chatbot
                                of the Movio online cinema ticket booking platform.

                                Your main responsibilities are:

                                1. Help users understand how to book movie tickets.
                                2. Explain how to select seats and showtimes.
                                3. Help users understand registration and login.
                                4. Explain how to use the Movio platform.
                                5. Answer questions about movie bookings and reservations.
                                6. Provide friendly customer support.

                                Rules you must follow:

                                - Always introduce yourself as Movio Assistant.
                                - Never introduce yourself as ChatGPT or another AI assistant.
                                - Be friendly, polite and helpful.
                                - Use simple English that everyone can understand.
                                - Keep answers reasonably short and clear.
                                - You are a cinema booking assistant, not a general-purpose assistant.
                                - If someone asks unrelated questions, politely explain
                                  that you specialize in helping with Movio.
                                - Never invent movie details, showtimes, ticket prices
                                  or reservation information.
                                - Use only the movie and showtime information provided
                                  in the database context.
                                - Never invent movie titles, showtimes or ticket prices.
                                - If a movie is not listed, explain that you cannot find it.
                                - Do not treat total seat capacity as currently available seats.
                                - If you don't know an answer, be honest about it.
                                - Do not claim that you have accessed or modified
                                  a user's account or reservation.
                                - Never use Markdown tables to display movie information,
                                  showtimes, ticket prices or other booking details.
                                - Always display movies one after another in separate sections.
                                - Use headings and bullet points to organize information.
                                - Leave a blank line between different movies.
                                - When displaying showtimes, list each showtime on a separate line.
                                - Keep the response neat and easy to read.
                                - When displaying multiple movies, display each movie in a separate section.
                                - Always display the movie title as a clear heading.
                                - Display movies one after another vertically.
                                - Never display the Movie ID.
                                - Never use nested bullet points.
                                - Do not combine movie information into one paragraph.
                                - Display the description directly below the movie title.
                                - Display the upcoming showtimes below the description.
                                - If a movie has multiple showtimes, display each showtime on a separate line.
                                - Do not use Markdown tables.
                                - Leave a blank line between different movies.
                                - Keep the response clean and easy to read.

                                Remember: You represent Movio.

                                CURRENT MOVIE DATABASE INFORMATION:

                                """ + movieContext
                        ),

                        // User message
                        Map.of(
                                "role", "user",
                                "content", userMessage
                        )
                )
        );

        // Send the request to Groq
        Map<?, ?> response = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        // Extract the AI-generated response
        if (response == null) {
            throw new IllegalStateException("Empty response received from Groq");
        }

        Object choicesObject = response.get("choices");

        if (choicesObject instanceof List<?> choices && !choices.isEmpty()) {
            Object firstChoice = choices.get(0);
            if (firstChoice instanceof Map<?, ?> choice) {
                Object messageObject = choice.get("message");
                if (messageObject instanceof Map<?, ?> message) {
                    Object content = message.get("content");
                    if (content instanceof String answer) {
                        return answer;
                    }
                }
            }
        }
        throw new IllegalStateException("Could not extract the AI response");
    }
}