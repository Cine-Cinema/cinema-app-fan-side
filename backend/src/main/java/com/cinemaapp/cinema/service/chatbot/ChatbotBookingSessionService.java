package com.cinemaapp.cinema.service.chatbot;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ChatbotBookingSessionService {

    private final ConcurrentMap<String, ChatbotBookingSession> sessions =
            new ConcurrentHashMap<>();

    public ChatbotBookingSession getOrCreateSession(String fanEmail) {
        return sessions.computeIfAbsent(
                fanEmail,
                email -> new ChatbotBookingSession()
        );
    }

    public void saveSession(String fanEmail, ChatbotBookingSession session) {
        sessions.put(fanEmail, session);
    }

    public void clearSession(String fanEmail) {
        sessions.remove(fanEmail);
    }

    public ChatbotBookingSession getSession(String fanEmail) {
        return sessions.get(fanEmail);
    }

    public boolean hasSession(String fanEmail) {
        return sessions.containsKey(fanEmail);
    }
}