package com.twitter.twitter.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public static UnauthorizedException missingToken() {
        return new UnauthorizedException("authorization token is required");
    }

    public static UnauthorizedException invalidToken() {
        return new UnauthorizedException("invalid or expired token");
    }
}
