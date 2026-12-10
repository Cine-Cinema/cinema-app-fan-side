package com.cinemaapp.cinema;

import com.cinemaapp.cinema.service.CinemaCatalogGrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CatalogStartupSync {

    private static final Logger logger =
            LoggerFactory.getLogger(CatalogStartupSync.class);

    private final CinemaCatalogGrpcClient cinemaCatalogGrpcClient;

    public CatalogStartupSync(
            CinemaCatalogGrpcClient cinemaCatalogGrpcClient) {

        this.cinemaCatalogGrpcClient = cinemaCatalogGrpcClient;
    }

    // Automatically synchronize the catalog after startup
    @EventListener(ApplicationReadyEvent.class)
    public void synchronizeCatalogOnStartup() {

        logger.info("Starting automatic cinema catalog synchronization...");

        try {

            int showtimesReceived = cinemaCatalogGrpcClient.synchronizeNewCatalog();

            logger.info(
                    "Catalog synchronization completed successfully. Received {} showtimes.",
                    showtimesReceived
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to synchronize the cinema catalog during startup.",
                    e
            );
        }
    }
}