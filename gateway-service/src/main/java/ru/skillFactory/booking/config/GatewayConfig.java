package ru.skillFactory.booking.config;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {
    private final AuthenticationFilter filter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("booking-service-swagger", r -> r
                        .path("/booking-service/swagger-ui/**", "/booking-service/v3/api-docs/**")
                        .filters(f -> f
                                .removeRequestHeader("Cookie")
                                .rewritePath("/booking-service(?<segment>/?.*)", "${segment}"))
                        .uri("lb://booking-service"))
                .route("hotel-service-swagger", r -> r
                        .path("/hotel-service/swagger-ui/**", "/hotel-service/v3/api-docs/**")
                        .filters(f -> f
                                .removeRequestHeader("Cookie")
                                .rewritePath("/hotel-service(?<segment>/?.*)", "${segment}"))
                        .uri("lb://hotel-service"))
                .route("booking-service", r -> r
                        .path("/api/bookings/**", "/api/booking/**", "/user/**", "/refresh-token")
                        .filters(f -> f
                                .filter(filter)
                                .retry(config -> config
                                        .setRetries(3)
                                        .setMethods(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                                        .setBackoff(Duration.ofMillis(200), Duration.ofSeconds(2), 2, true)
                                        .setStatuses(
                                                HttpStatus.INTERNAL_SERVER_ERROR,
                                                HttpStatus.BAD_GATEWAY,
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                HttpStatus.GATEWAY_TIMEOUT
                                        ))
                                .circuitBreaker(c -> c.setName("bookingServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback"))
                                .removeRequestHeader("Cookie"))
                        .uri("lb://booking-service"))
                .route("hotel-service", r -> r
                        .path("/api/hotels/**", "/api/rooms/**")
                        .filters(f -> f
                                .filter(filter)
                                .retry(config -> config
                                        .setRetries(3)
                                        .setMethods(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                                        .setBackoff(Duration.ofMillis(200), Duration.ofSeconds(1), 2, true)
                                        .setStatuses(
                                                HttpStatus.INTERNAL_SERVER_ERROR,
                                                HttpStatus.BAD_GATEWAY,
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                HttpStatus.GATEWAY_TIMEOUT
                                        ))
                                .circuitBreaker(c -> c.setName("hotelServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback"))
                                .removeRequestHeader("Cookie"))
                        .uri("lb://hotel-service"))
                .build();
    }
}
