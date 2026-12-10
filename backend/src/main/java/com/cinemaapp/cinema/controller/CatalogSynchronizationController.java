package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.service.CinemaCatalogGrpcClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test/catalog")
public class CatalogSynchronizationController {

    private final CinemaCatalogGrpcClient cinemaCatalogGrpcClient;

    public CatalogSynchronizationController(
            CinemaCatalogGrpcClient cinemaCatalogGrpcClient
    ) {
        this.cinemaCatalogGrpcClient = cinemaCatalogGrpcClient;
    }

    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> synchronizeCatalog() {

        int count = cinemaCatalogGrpcClient.synchronizeNewCatalog();

        return ResponseEntity.ok(Map.of(
                "message", "Catalog synchronized successfully",
                "showtimesReceived", count
        ));
    }
}