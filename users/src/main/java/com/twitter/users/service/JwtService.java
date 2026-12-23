package com.twitter.users.service;

import com.twitter.users.config.AppProperties;
import com.twitter.users.domain.User;
import com.twitter.users.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public record IssuedToken(String value, Instant expiresAt) {
    }

    private final SecretKey key;
    private final AppProperties properties;
    private final Clock clock;

    public JwtService(AppProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public IssuedToken issue(User user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.getJwt().getTtl());
        String token = Jwts.builder()
                .subject(String.valueOf(user.id()))
                .claim("email", user.email().value())
                .claim("firstname", user.firstname().value())
                .claim("lastname", user.lastname().value())
                .claim("roles", user.roleNames())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
        return new IssuedToken(token, expiresAt);
    }

    public long requireUserId(String authorization) {
        String token = bearerToken(authorization);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Long.parseLong(claims.getSubject());
        } catch (JwtException | IllegalArgumentException exception) {
            throw UnauthorizedException.invalidToken();
        }
    }

    public static String bearerToken(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw UnauthorizedException.missingToken();
        }
        String value = authorization.trim();
        if (value.regionMatches(true, 0, "Bearer ", 0, 7)) {
            String token = value.substring(7).trim();
            if (!token.isEmpty()) {
                return token;
            }
        }
        throw UnauthorizedException.invalidToken();
    }
}
