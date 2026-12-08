package com.cinemaapp.cinema.service;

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

    public GroqChatService() {
        this.restClient = RestClient.builder().build();
    }

    public String sendMessage(String userMessage) {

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
                                - If you don't know an answer, be honest about it.
                                - Do not claim that you have accessed or modified
                                  a user's account or reservation.

                                Remember: You represent Movio.
                                """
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