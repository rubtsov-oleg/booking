package ru.skillFactory.booking.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class CorrelationFilter implements GlobalFilter, Ordered {
    private static final String RID = "X-Request-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange ex, GatewayFilterChain chain) {
        var req = ex.getRequest();
        var id = req.getHeaders().getFirst(RID);
        if (id == null) id = java.util.UUID.randomUUID().toString();
        String finalId = id;
        var mutated = req.mutate().headers(h -> h.set(RID, finalId)).build();
        ex.getResponse().getHeaders().set(RID, id);
        return chain.filter(ex.mutate().request(mutated).build());
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
