package com.twitter.twitter.web;

import com.twitter.twitter.contracts.ApiResponse;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.domain.UsersGateway;
import com.twitter.twitter.exception.UnauthorizedException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class SessionAuthFilter implements WebFilter, Ordered {

    public static final String SESSION_HEADER = "X-Session-Id";
    public static final String CURRENT_USER_ATTR = "currentUser";

    private final UsersGateway users;
    private final ObjectMapper objectMapper;

    public SessionAuthFilter(UsersGateway users, ObjectMapper objectMapper) {
        this.users = users;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (!path.startsWith("/api/v1/") || HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        String raw = exchange.getRequest().getHeaders().getFirst(SESSION_HEADER);
        long sessionId;
        try {
            sessionId = parseSessionId(raw);
        } catch (UnauthorizedException exception) {
            return writeUnauthorized(exchange, exception.getMessage());
        }

        return users.resolveCaller(sessionId)
                .flatMap(user -> {
                    exchange.getAttributes().put(CURRENT_USER_ATTR, user);
                    return chain.filter(exchange);
                })
                .onErrorResume(UnauthorizedException.class, error -> writeUnauthorized(exchange, error.getMessage()));
    }

    public static UserDto requireUser(ServerWebExchange exchange) {
        Object value = exchange.getAttribute(CURRENT_USER_ATTR);
        if (!(value instanceof UserDto user)) {
            throw UnauthorizedException.invalidSession();
        }
        return user;
    }

    private static long parseSessionId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw UnauthorizedException.invalidSession();
        }
        try {
            long value = Long.parseLong(raw.trim());
            if (value <= 0) {
                throw UnauthorizedException.invalidSession();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw UnauthorizedException.invalidSession();
        }
    }

    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.OK);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(ApiResponse.fail(401, message));
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception exception) {
            exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}
