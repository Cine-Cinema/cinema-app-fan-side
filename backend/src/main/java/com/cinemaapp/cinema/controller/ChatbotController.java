package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.dto.ChatbotRequest;
import com.cinemaapp.cinema.dto.ChatbotResponse;
import com.cinemaapp.cinema.service.GroqChatService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final GroqChatService groqChatService;

    public ChatbotController(GroqChatService groqChatService) {
        this.groqChatService = groqChatService;
    }

    @PostMapping
    public ChatbotResponse chat(@RequestBody ChatbotRequest request) {

        String userMessage = request.getMessage();

        System.out.println("CHAT HISTORY RECEIVED: " + request.getHistory());

        if (userMessage == null || userMessage.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        String reply = groqChatService.sendMessage(
                userMessage,
                request.getHistory()
        );

        return new ChatbotResponse(
                "TEXT",
                reply,
                Map.of()
        );
    }
}