package uidt.sn.API_Gateway.filter;


import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        System.out.println("🟢 Request: " + path + " at " + LocalDateTime.now());

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> {
                    System.out.println("🔵 Response sent for: " + path);
                }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}