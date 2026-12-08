package com.cinemaapp.cinema.controller;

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
    public Map<String, String> chat(@RequestBody Map<String, String> request) {

        String userMessage = request.get("message");

        if (userMessage == null || userMessage.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        String reply = groqChatService.sendMessage(userMessage);

        return Map.of("reply", reply);
    }
}