package com.cinemaapp.cinema.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class SmsService {

    private final RestClient restClient;

    @Value("${notify.sms.user-id}")
    private String userId;

    @Value("${notify.sms.api-key}")
    private String apiKey;

    @Value("${notify.sms.sender-id}")
    private String senderId;

    @Value("${notify.sms.enabled:true}")
    private boolean smsEnabled;

    public SmsService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://app.notify.lk")
                .build();
    }

    public void sendBookingConfirmation(String phone, String message) {
        if (!smsEnabled) {
            System.out.println("SMS sending is disabled. Message: " + message);
            return;
        }

        // Convert the phone number into international format
        String formattedPhone = formatPhoneNumber(phone);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("user_id", userId);
        form.add("api_key", apiKey);
        form.add("sender_id", senderId);
        form.add("to", formattedPhone);
        form.add("message", message);

        String response = restClient.post()
                .uri("/api/v1/send")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(String.class);

        System.out.println("SMS response: " + response);
    }

    private String formatPhoneNumber(String phone) {

        phone = phone.replaceAll("[^0-9]", "");

        if (phone.startsWith("0")) {
            return "94" + phone.substring(1);
        }

        if (phone.startsWith("94")) {
            return phone;
        }

        throw new IllegalArgumentException("Invalid Sri Lankan phone number");
    }
}