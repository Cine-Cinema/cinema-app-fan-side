package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.dto.ChatbotRequest;
import com.cinemaapp.cinema.dto.ChatbotResponse;
import com.cinemaapp.cinema.service.GroqChatService;
import com.cinemaapp.cinema.service.chatbot.ChatbotBookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final GroqChatService groqChatService;
    private final ChatbotBookingService bookingService;

    public ChatbotController(
            GroqChatService groqChatService,
            ChatbotBookingService bookingService
    ) {
        this.groqChatService = groqChatService;
        this.bookingService = bookingService;
    }

    @PostMapping
    public ChatbotResponse chat(
            @RequestBody ChatbotRequest request,
            Authentication authentication
    ) {
        String userMessage = request.getMessage();

        if (userMessage == null || userMessage.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        String fanEmail = authentication.getName();

        ChatbotResponse bookingResponse =
                bookingService.handleMessage(fanEmail, userMessage);

        if (bookingResponse != null) {
            return bookingResponse;
        }

        String reply = groqChatService.sendMessage(
                userMessage,
                request.getHistory()
        );

        return new ChatbotResponse("TEXT", reply, Map.of());
    }

    @DeleteMapping("/booking-session")
    public ResponseEntity<Void> clearBookingSession(
            Authentication authentication
    ) {
        bookingService.clearSession(authentication.getName());

        return ResponseEntity.noContent().build();
    }
}