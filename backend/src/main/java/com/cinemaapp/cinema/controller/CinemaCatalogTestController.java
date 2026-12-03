package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.service.CinemaCatalogGrpcClient;
import com.cinemaapp.cinema.grpc.generated.ShowtimeSnapshot;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CinemaCatalogTestController {

    private final CinemaCatalogGrpcClient cinemaCatalogGrpcClient;

    public CinemaCatalogTestController(
            CinemaCatalogGrpcClient cinemaCatalogGrpcClient) {

        this.cinemaCatalogGrpcClient = cinemaCatalogGrpcClient;
    }

    @GetMapping("/api/test/cinema-showtimes")
    public List<String> getCinemaShowtimes() {

        List<ShowtimeSnapshot> showtimes =
                cinemaCatalogGrpcClient.getShowtimesFromCinema();

        return showtimes.stream()
                .map(ShowtimeSnapshot::toString)
                .toList();
    }
}