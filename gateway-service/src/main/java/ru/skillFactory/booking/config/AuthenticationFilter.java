package ru.skillFactory.booking.config;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class AuthenticationFilter implements GatewayFilter {
    private static final List<String> OPEN = List.of(
            "/actuator", "/v3/api-docs", "/swagger"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange ex, GatewayFilterChain chain) {
        var path = ex.getRequest().getPath().value();
        if (OPEN.stream().anyMatch(path::startsWith)) return chain.filter(ex);

        if (path.startsWith("/api/")) {
            if (path.matches("^/api/rooms/[^/]+/(confirm-availability|release)(/.*)?$")) {
                ex.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
                return ex.getResponse().setComplete();
            }
            var auth = ex.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (auth == null || !auth.startsWith("Bearer ")) {
                ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return ex.getResponse().setComplete();
            }
        }
        return chain.filter(ex);
    }
}
