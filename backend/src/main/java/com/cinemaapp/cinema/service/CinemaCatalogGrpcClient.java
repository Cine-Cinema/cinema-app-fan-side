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

    // Injecting the catalog synchronization service
    private final CatalogSynchronizationService catalogSynchronizationService;

    public CinemaCatalogGrpcClient(
            CatalogServiceGrpc.CatalogServiceBlockingStub catalogStub,
            CatalogSynchronizationService catalogSynchronizationService) {

        this.catalogStub = catalogStub;
        this.catalogSynchronizationService = catalogSynchronizationService;
    }

    public List<ShowtimeSnapshot> getShowtimesFromCinema() {

        List<ShowtimeSnapshot> showtimes = new ArrayList<>();

        // Creating the request
        ListShowtimesRequest request =
                ListShowtimesRequest.newBuilder().build();

        // Calling the cinema backend
        Iterator<ShowtimeSnapshot> response =
                catalogStub.listShowtimes(request);

        // Collecting the response
        while (response.hasNext()) {
            showtimes.add(response.next());
        }

        return showtimes;
    }

    // Request the catalog and save only new records in the fan-side database
    public int synchronizeNewCatalog() {

        // STEP 1: Get showtimes from cinema through gRPC
        List<ShowtimeSnapshot> showtimes = getShowtimesFromCinema();

        // STEP 2: Insert only new movies and showtimes
        int newShowtimesAdded =
                catalogSynchronizationService.synchronizeNewCatalog(showtimes);

        // STEP 3: Return the number of newly added showtimes
        return newShowtimesAdded;
    }
}