package com.twitter.users.exception;

public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public static ForbiddenException adminRequired() {
        return new ForbiddenException("administrator role required");
    }
}
