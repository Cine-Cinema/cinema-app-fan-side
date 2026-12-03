package com.cinemaapp.cinema.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration          // Tells Spring that this class contains configuration.
public class RestClientConfig {

    @Bean       // Tells Spring to create and manage the returned object
    public RestClient.Builder restClientBuilder() {     // Creates a builder that can be used to configure an HTTP client.
        return RestClient.builder();
    }
}