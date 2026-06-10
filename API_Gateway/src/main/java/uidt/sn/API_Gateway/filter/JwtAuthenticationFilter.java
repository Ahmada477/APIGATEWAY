package uidt.sn.API_Gateway.filter;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;
import uidt.sn.API_Gateway.security.JwtUtil;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // 🔓 ROUTES PUBLIQUES
        if (path.startsWith("/auth")) {
            return chain.filter(exchange);
        }

        // 🔐 HEADER AUTH
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Token manquant", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        try {
            // ✔ Validation
            Claims claims = jwtUtil.extractClaims(token);

            String username = claims.getSubject();
            String role = claims.get("role", String.class);

            // 🔒 CONTROLE DES ROLES

            if (path.startsWith("/events") &&
                    !(role.equals("ADMIN") || role.equals("ORGANIZER"))) {
                return onError(exchange, "Accès refusé EVENTS", HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/logistics") &&
                    !(role.equals("ADMIN") || role.equals("ORGANIZER"))) {
                return onError(exchange, "Accès refusé LOGISTICS", HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/registrations") &&
                    !(role.equals("USER") || role.equals("ORGANIZER") || role.equals("ADMIN"))) {
                return onError(exchange, "Accès refusé REGISTRATION", HttpStatus.FORBIDDEN);
            }
            // 👥 GUEST SERVICE
            if (path.startsWith("/guests") &&
                    !(role.equals("ADMIN") || role.equals("ORGANIZER"))) {
                return onError(exchange, "Accès refusé GUESTS", HttpStatus.FORBIDDEN);
            }

            // 🔥 Injection vers microservices
            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(builder -> builder
                            .header("X-User", username)
                            .header("X-Role", role))
                    .build();

            return chain.filter(mutatedExchange);

        } catch (Exception e) {
            return onError(exchange, "Token invalide", HttpStatus.UNAUTHORIZED);
        }
    }

    // 🔥 Gestion des erreurs propre
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(message.getBytes()))
        );
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(msg.getBytes()))
        );
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String msg) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(msg.getBytes()))
        );
    }

    // 🔥 Priorité du filtre
    @Override
    public int getOrder() {
        return -1;
    }
}