package com.cinemaapp.cinema;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.cinemaapp.cinema.grpc.generated.CatalogServiceGrpc;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
// Find the generated CatalogServiceBlockingStub
// Create a client for it
// Connect it to the channel named cinema
// Make it available for injection into other Java classes.
@ImportGrpcClients(
        target = "cinema",
        types = CatalogServiceGrpc.CatalogServiceBlockingStub.class
)
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
