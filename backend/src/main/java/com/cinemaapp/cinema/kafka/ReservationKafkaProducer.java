package com.cinemaapp.cinema.kafka;

import com.cinemaapp.cinema.dto.reservation.CinemaReservationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class ReservationKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    @Value("${app.kafka.reservation.request-topic}")
    private String reservationRequestTopic;

    public ReservationKafkaProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void sendReservationRequest(CinemaReservationRequest request) {

        try {
            String message = jsonMapper.writeValueAsString(request);

            kafkaTemplate.send(
                    reservationRequestTopic,
                    request.getReservationId(),
                    message
            );

            System.out.println(
                    "Reservation request sent to Kafka. Reservation ID: "
                            + request.getReservationId()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to send reservation request to Kafka", e);
        }
    }
}