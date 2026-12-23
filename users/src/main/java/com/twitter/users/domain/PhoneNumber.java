package com.twitter.users.domain;

import com.twitter.users.exception.ValidationException;
import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final int MAX_LENGTH = 20;

    public static PhoneNumber optional(String raw) {
        if (raw == null || raw.isBlank()) {
            return none();
        }
        String normalized = raw.trim();
        if (normalized.length() > MAX_LENGTH || !PATTERN.matcher(normalized).matches()) {
            throw new ValidationException("phone_number is invalid");
        }
        return new PhoneNumber(normalized);
    }

    public static PhoneNumber none() {
        return new PhoneNumber(null);
    }

    public static PhoneNumber restore(String stored) {
        return new PhoneNumber(stored);
    }

    public boolean isPresent() {
        return value != null;
    }
}
