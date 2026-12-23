package com.twitter.twitter.service;

import com.twitter.twitter.config.AppProperties;
import com.twitter.twitter.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;

    public JwtService(AppProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public long requireUserId(String authorization) {
        String token = bearerToken(authorization);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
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
