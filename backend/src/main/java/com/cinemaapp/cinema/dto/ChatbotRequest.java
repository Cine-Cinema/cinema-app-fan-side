package com.cinemaapp.cinema.dto;

import java.util.List;
import java.util.Map;

public class ChatbotRequest {

    private String message;
    private List<Map<String, String>> history;

    public ChatbotRequest() {}

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Map<String, String>> getHistory() {
        return history;
    }

    public void setHistory(List<Map<String, String>> history) {
        this.history = history;
    }
}