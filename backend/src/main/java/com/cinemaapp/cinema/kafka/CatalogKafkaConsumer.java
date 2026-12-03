package com.cinemaapp.cinema.kafka;

import com.cinemaapp.cinema.service.CatalogSynchronizationService;

import org.springframework.stereotype.Component;

@Component
public class CatalogKafkaConsumer {

    private final CatalogSynchronizationService catalogSynchronizationService;

    public CatalogKafkaConsumer(
            CatalogSynchronizationService catalogSynchronizationService
    ) {
        this.catalogSynchronizationService = catalogSynchronizationService;
    }
}