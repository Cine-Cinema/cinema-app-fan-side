package com.cinemaapp.cinema.kafka;

import com.cinemaapp.cinema.dto.catalog.CatalogSnapshot;
import com.cinemaapp.cinema.service.CatalogSynchronizationService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class CatalogKafkaConsumer {

    private final JsonMapper jsonMapper;
    private final CatalogSynchronizationService catalogSynchronizationService;


    public CatalogKafkaConsumer(
            JsonMapper jsonMapper,
            CatalogSynchronizationService catalogSynchronizationService
    ) {
        this.jsonMapper = jsonMapper;
        this.catalogSynchronizationService = catalogSynchronizationService;
    }

    @KafkaListener(
            topics = "${app.kafka.catalog.topic}",
            groupId = "fan-catalog-group"
    )
    public void consumeCatalogUpdate(String message) {

        try {
            CatalogSnapshot snapshot = jsonMapper.readValue(
                    message,
                    CatalogSnapshot.class
            );

            System.out.println(
                    "Received catalog update for showtime ID: "
                            + snapshot.getShowtimeId()
            );

            catalogSynchronizationService.synchronizeCatalog(snapshot);

            System.out.println(
                    "Successfully synchronized showtime ID: "
                            + snapshot.getShowtimeId()
            );

        } catch (Exception e) {
            System.err.println("Failed to process catalog update: " + e.getMessage());
            throw new RuntimeException("Catalog synchronization failed", e);
        }
    }
}