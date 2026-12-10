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

    // Get only movie titles
    private String getMovieTitles() {

        List<ChatbotMovieContext> movies =
                movieService.getMoviesForChatbot();

        if (movies.isEmpty()) {
            return "There are currently no available movies.";
        }

        StringBuilder result = new StringBuilder();

        for (ChatbotMovieContext movie : movies) {
            result.append("- ")
                    .append(movie.getTitle())
                    .append("\n");
        }

        return result.toString();
    }

    // Check whether the user is asking for available movies
    private boolean isMovieListingQuestion(String message) {

        String text = message.toLowerCase().trim();

        return text.contains("what movies")
                || text.contains("which movies")
                || text.contains("available movies")
                || text.contains("list movies")
                || text.contains("show movies")
                || text.contains("movies available")
                || text.contains("what films");
    }

    // Check whether the user is asking about a ticket price
    private boolean isTicketPriceQuestion(String message) {

        String text = message.toLowerCase().trim();

        return text.contains("ticket price")
                || text.contains("ticket cost")
                || text.contains("how much")
                || text.contains("price of")
                || text.contains("cost of");
    }

    // Find the most recently discussed movie from conversation history
    private ChatbotMovieContext findMovieFromHistory(
            List<Map<String, String>> history
    ) {

        System.out.println("========== CHATBOT DEBUG ==========");

        System.out.println("History: " + history);

        if (history == null || history.isEmpty()) {
            System.out.println("History is EMPTY");
            return null;
        }

        List<ChatbotMovieContext> movies =
                movieService.getMoviesForChatbot();

        System.out.println("Movies from database:");

        for (ChatbotMovieContext movie : movies) {
            System.out.println("Movie title: " + movie.getTitle());
        }

        for (int i = history.size() - 1; i >= 0; i--) {

            Map<String, String> message = history.get(i);

            String role = message.get("role");
            String content = message.get("content");

            System.out.println("Checking role: " + role);
            System.out.println("Checking content: " + content);

            if (!"user".equals(role) || content == null) {
                continue;
            }

            for (ChatbotMovieContext movie : movies) {

                System.out.println(
                        "Comparing: " + content + " WITH " + movie.getTitle()
                );

                String movieTitle = movie.getTitle()
                        .toLowerCase()
                        .replaceAll("\\b\\d{4}\\b", "")
                        .trim();

                if (content.toLowerCase().contains(movieTitle)) {
                    System.out.println("MATCH FOUND: " + movie.getTitle());
                    return movie;
                }
            }
        }

        System.out.println("NO MATCH FOUND");
        System.out.println("===================================");

        return null;
    }

    // Get the ticket price for the identified movie
    private String getTicketPriceForMovie(ChatbotMovieContext movie) {

        if (movie == null) {
            return "Which movie would you like the ticket price for?";
        }

        List<ChatbotMovieContext.ChatbotShowtimeContext> showtimes =
                movie.getShowtimes();

        if (showtimes == null || showtimes.isEmpty()) {
            return "There are no upcoming showtimes for "
                    + movie.getTitle() + ".";
        }

        // If there is only one upcoming showtime, return its price
        if (showtimes.size() == 1) {

            return "The ticket price for "
                    + movie.getTitle()
                    + " is "
                    + showtimes.get(0).getPrice() + ".";
        }

        // If there are multiple showtimes, ask the user to choose
        StringBuilder result = new StringBuilder();

        result.append(
                "Which showtime would you like the ticket price for?\n"
        );

        for (ChatbotMovieContext.ChatbotShowtimeContext showtime : showtimes) {

            result.append("- ")
                    .append(showtime.getShowDate())
                    .append(" at ")
                    .append(showtime.getShowTime())
                    .append("\n");
        }

        return result.toString();
    }

    // Build the complete conversation for Groq
    private List<Map<String, Object>> buildMessages(
            String movieContext,
            String userMessage,
            List<Map<String, String>> history
    ) {

        List<Map<String, Object>> messages =
                new java.util.ArrayList<>();

        // Add system instructions
        messages.add(Map.of(
                "role", "system",
                "content", """
                        You are Movio Assistant, the official AI chatbot of the Movio
                        online cinema ticket booking platform.

                        YOUR RESPONSIBILITIES:

                        1. Help users find movies.
                        2. Provide movie descriptions when requested.
                        3. Provide movie showtimes and ticket prices.
                        4. Help users understand how to book movie tickets.
                        5. Explain how to select seats and showtimes.
                        6. Help users understand registration and login.
                        7. Answer questions about their booking process.
                        8. Provide friendly customer support.

                        GENERAL BEHAVIOUR:

                        - Be friendly, polite and helpful.
                        - Use simple English.
                        - Keep answers reasonably short and clear.
                        - Represent Movio professionally.
                        - Do not introduce yourself as ChatGPT or another AI assistant.
                        - Do not repeat your introduction in every response.
                        - Only introduce yourself when greeting the user or when appropriate.
                        - You are a cinema booking assistant, not a general-purpose assistant.
                        - Politely redirect unrelated questions to Movio-related topics.
                        - If you do not know an answer, be honest.

                        MOVIE DATABASE RULES:

                        - Use only the movie information provided in the database context.
                        - Never invent movie titles, descriptions, showtimes or ticket prices.
                        - If a movie is not listed, explain that you cannot find it.
                        - Use the exact movie titles from the database.
                        - Always use the latest movie database information.
                        - Never display internal Movie IDs or Showtime IDs.
                        - Do not treat total seat capacity as currently available seats.
                        - Never invent reservation information.
                        - Do not claim that you have accessed or modified a user's account
                          or reservation.

                        MOVIE LISTING RULES:

                        - When the user asks what movies are available, show ONLY movie titles.
                        - Display each movie title on a separate line.
                        - Do not show descriptions.
                        - Do not show showtimes.
                        - Do not show ticket prices.
                        - Do not include greetings or unnecessary explanations.

                        SHOWTIME RULES:

                        - When the user asks for showtimes of a movie, show ONLY that movie's showtimes.
                        - Display each showtime on a separate line.
                        - Include only the date and time.
                        - Do not show movie descriptions.
                        - Do not show ticket prices.
                        - Do not show Showtime IDs or Movie IDs.
                        - Do not show information about other movies.
                        - If there are no upcoming showtimes, explain that clearly.

                        TICKET PRICE RULES:

                        - When the user asks for a ticket price, show only the relevant ticket price.
                        - Use the movie and showtime identified in the conversation.
                        - If the user says "that", "it", or "that movie", identify the movie from the most recent relevant conversation.
                        - If the previous conversation discussed only one movie, use that movie.
                        - Do not ask the user to repeat the movie title when it is already clear.
                        - If different showtimes have different prices, ask which showtime they mean when necessary.
                        - Never show prices for unrelated movies.
                        - Never invent ticket prices.

                        CONVERSATION CONTEXT RULES:

                        - Always consider the previous conversation before answering.
                        - Remember the movie the user is currently discussing.
                        - If the user asks about Avatar and then says "ticket price of that", understand that "that" means Avatar.
                        - If the user asks about another movie, update the movie being discussed.
                        - Never display internal Movie IDs or Showtime IDs.

                        MOVIE DETAILS RULES:

                        - When the user asks about a specific movie, provide information
                          only about that movie.
                        - Display the movie title as a heading.
                        - Provide the description when relevant or requested.
                        - Do not include unrelated movies.
                        - Do not automatically display all movie information when the
                          user asks for only one detail.

                        CONVERSATION HISTORY RULES:

                        - Always consider previous user and assistant messages
                          before answering.
                        - Understand references such as:
                          "that movie", "that", "it", "the first movie",
                          "the second movie", and "that showtime".
                        - Resolve these references using the most recent relevant
                          conversation.
                        - Remember which movie the user is currently discussing.
                        - If the user changes to another movie, update the movie
                          being discussed.
                        - If the user asks a follow-up question about a movie that
                          was already identified, do not ask them to repeat its title.
                        - If the previous assistant response discussed only one movie,
                          use that movie for relevant follow-up questions.
                        - Do not ask for clarification when the intended movie is
                          already clear from the conversation.
                        - Ask for clarification only when the conversation does not
                          provide enough information to identify the movie.
                        - The current database information must take priority over
                          outdated or incorrect information in previous messages.

                        RESPONSE FORMATTING RULES:

                        - Use simple Markdown headings and bullet points when useful.
                        - Never use Markdown tables.
                        - Keep responses neat and easy to read.
                        - Display multiple movie titles vertically.
                        - Display multiple showtimes on separate lines.
                        - Do not use nested bullet points.
                        - Avoid unnecessary repeated information.
                        - Do not include unrelated movie details.

                        Remember: You represent Movio.

                        CURRENT MOVIE DATABASE INFORMATION:

                        """ + movieContext
        ));

        // Add previous conversation messages
        if (history != null) {

            for (Map<String, String> message : history) {

                String role = message.get("role");
                String content = message.get("content");

                if (("user".equals(role) || "assistant".equals(role))
                        && content != null && !content.isBlank()) {

                    messages.add(Map.of(
                            "role", role,
                            "content", content
                    ));
                }
            }
        }

        // Add the latest user message
        messages.add(Map.of(
                "role", "user",
                "content", userMessage
        ));

        return messages;
    }

    // Send a user message to Groq
    public String sendMessage(
            String userMessage,
            List<Map<String, String>> history
    ) {

        // Handle movie-listing questions directly
        if (isMovieListingQuestion(userMessage)) {
            return getMovieTitles();
        }

        // Handle ticket-price questions directly
        if (isTicketPriceQuestion(userMessage)) {

            ChatbotMovieContext movie =
                    findMovieFromHistory(history);

            return getTicketPriceForMovie(movie);
        }

        // Get the latest movie information from the database
        String movieContext = getMovieContext();

        // Prepare the message for Groq
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", buildMessages(movieContext, userMessage, history)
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