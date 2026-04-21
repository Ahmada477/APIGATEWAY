package uidt.sn.API_Gateway.filter;

<<<<<<< HEAD
=======

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
>>>>>>> 6f0f4ca (mes modifications locales)
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();
        log.info("Request: {}", path);

        System.out.println("🟢 Request: " + path + " at " + LocalDateTime.now());

        long start = System.currentTimeMillis();

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> {
                    long duration = System.currentTimeMillis() - start;
                    System.out.println("Temps: " + duration + "ms");
                }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}