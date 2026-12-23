package com.twitter.twitter.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twitter.twitter.contracts.ApiResponse;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.domain.UsersGateway;
import com.twitter.twitter.exception.NotFoundException;
import com.twitter.twitter.exception.UnauthorizedException;
import com.twitter.twitter.service.JwtService;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements WebFilter, Ordered {

    public static final String CURRENT_USER_ATTR = "currentUser";

    private final JwtService jwt;
    private final UsersGateway users;
    private final ObjectMapper objectMapper;

    public JwtAuthFilter(JwtService jwt, UsersGateway users, ObjectMapper objectMapper) {
        this.jwt = jwt;
        this.users = users;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (!path.startsWith("/api/v1/") || HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        long userId;
        try {
            userId = jwt.requireUserId(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        } catch (UnauthorizedException exception) {
            return writeUnauthorized(exchange, exception.getMessage());
        }

        return users.getUserWithRoles(userId)
                .flatMap(user -> {
                    exchange.getAttributes().put(CURRENT_USER_ATTR, user);
                    return chain.filter(exchange);
                })
                .onErrorResume(NotFoundException.class, error -> writeUnauthorized(
                        exchange,
                        UnauthorizedException.invalidToken().getMessage()
                ))
                .onErrorResume(UnauthorizedException.class, error -> writeUnauthorized(exchange, error.getMessage()));
    }

    public static UserDto requireUser(ServerWebExchange exchange) {
        Object value = exchange.getAttribute(CURRENT_USER_ATTR);
        if (!(value instanceof UserDto user)) {
            throw UnauthorizedException.invalidToken();
        }
        return user;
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
