package com.twitter.users.domain;

import com.twitter.users.exception.ValidationException;

public record PersonName(String value) {

    private static final int MAX_LENGTH = 255;

    public PersonName {
        if (value == null || value.isBlank()) {
            throw new ValidationException("name is required");
        }
    }

    public static PersonName parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("name is required");
        }
        String normalized = raw.trim();
        if (normalized.length() > MAX_LENGTH) {
            throw new ValidationException("name is too long");
        }
        return new PersonName(normalized);
    }

    public static PersonName restore(String stored) {
        return new PersonName(stored);
    }
}
