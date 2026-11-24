package com.twitter.twitter.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public static UnauthorizedException invalidSession() {
        return new UnauthorizedException("invalid or expired session");
    }
}
