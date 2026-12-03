package com.cinemaapp.cinema.kafka;

import com.cinemaapp.cinema.dto.catalog.CatalogSnapshot;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class CatalogKafkaConsumer {

    private final JsonMapper jsonMapper;

    public CatalogKafkaConsumer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(
            topics = "${app.kafka.catalog.topic}",
            groupId = "fan-catalog-group"
    )
    public void consumeCatalogUpdate(String message) {

        CatalogSnapshot snapshot = jsonMapper.readValue(
                message,
                CatalogSnapshot.class
        );

        System.out.println(
                "Received catalog update for showtime ID: "
                        + snapshot.getShowtimeId()
        );
    }
}