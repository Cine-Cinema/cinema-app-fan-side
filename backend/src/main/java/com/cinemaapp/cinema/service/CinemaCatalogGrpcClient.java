package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.grpc.generated.CatalogServiceGrpc;
import com.cinemaapp.cinema.grpc.generated.ListShowtimesRequest;
import com.cinemaapp.cinema.grpc.generated.ShowtimeSnapshot;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class CinemaCatalogGrpcClient {

    // Injecting the gRPC client
    private final CatalogServiceGrpc.CatalogServiceBlockingStub catalogStub;

    public CinemaCatalogGrpcClient(
            CatalogServiceGrpc.CatalogServiceBlockingStub catalogStub) {

        this.catalogStub = catalogStub;
    }

    public List<ShowtimeSnapshot> getShowtimesFromCinema() {

        List<ShowtimeSnapshot> showtimes = new ArrayList<>();

        ListShowtimesRequest request =
                ListShowtimesRequest.newBuilder().build();

        Iterator<ShowtimeSnapshot> response =
                catalogStub.listShowtimes(request);

        while (response.hasNext()) {
            showtimes.add(response.next());
        }

        return showtimes;
    }
}