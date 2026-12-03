package com.cinemaapp.cinema.kafka;

import com.cinemaapp.cinema.dto.reservation.CinemaReservationResult;
import com.cinemaapp.cinema.service.CinemaReservationResultService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReservationResultKafkaConsumer {

    private final JsonMapper jsonMapper;
    private final CinemaReservationResultService reservationResultService;

    public ReservationResultKafkaConsumer(
            JsonMapper jsonMapper,
            CinemaReservationResultService reservationResultService) {
        this.jsonMapper = jsonMapper;
        this.reservationResultService = reservationResultService;
    }

    @KafkaListener(
            topics = "${app.kafka.reservation.result-topic}",
            groupId = "fan-reservation-result-group"
    )
    public void consumeReservationResult(String message) {

        try {
            CinemaReservationResult result =
                    jsonMapper.readValue(message, CinemaReservationResult.class);

            System.out.println(
                    "Received reservation result: "
                            + result.getReservationId()
                            + " - "
                            + result.getStatus()
            );

            reservationResultService.processReservationResult(result);

        } catch (Exception e) {
            System.err.println(
                    "Failed to process reservation result: " + e.getMessage()
            );

            throw new RuntimeException(
                    "Reservation result processing failed", e
            );
        }
    }
}