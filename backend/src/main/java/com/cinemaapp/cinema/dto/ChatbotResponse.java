package com.cinemaapp.cinema.dto;

import java.util.Map;

public class ChatbotResponse {

    private String type;
    private String message;
    private Map<String, Object> data;

    public ChatbotResponse() {
    }

    public ChatbotResponse(
            String type,
            String message,
            Map<String, Object> data
    ) {
        this.type = type;
        this.message = message;
        this.data = data;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}