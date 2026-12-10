package com.cinemaapp.cinema.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CatalogSyncScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(CatalogSyncScheduler.class);

    private final CinemaCatalogGrpcClient cinemaCatalogGrpcClient;

    public CatalogSyncScheduler(
            CinemaCatalogGrpcClient cinemaCatalogGrpcClient) {
        this.cinemaCatalogGrpcClient = cinemaCatalogGrpcClient;
    }

    // Run catalog synchronization every day at 11:00 AM Sri Lanka time.
    @Scheduled(cron = "0 23 10 * * *", zone = "Asia/Colombo")
    public void synchronizeCatalogDaily() {

        logger.info("Starting daily cinema catalog synchronization...");

        try {
            int newShowtimesAdded =
                    cinemaCatalogGrpcClient.synchronizeNewCatalog();

            logger.info(
                    "Daily catalog synchronization completed. New showtimes added: {}",
                    newShowtimesAdded
            );

        } catch (Exception e) {
            logger.error(
                    "Daily cinema catalog synchronization failed.",
                    e
            );
        }
    }
}