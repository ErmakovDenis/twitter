package com.twitter.users.domain;

import com.twitter.users.exception.ValidationException;
import java.util.Locale;
import java.util.Set;

public final class RoleName {

    public static final String GUEST = "guest";
    public static final String PRODUCER = "producer";
    public static final String SUBSCRIBER = "subscriber";
    public static final String ADMINISTRATOR = "administrator";

    private static final Set<String> KNOWN = Set.of(GUEST, PRODUCER, SUBSCRIBER, ADMINISTRATOR);

    private RoleName() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("role is required");
        }
        String name = raw.trim().toLowerCase(Locale.ROOT);
        if (!KNOWN.contains(name)) {
            throw new ValidationException("unknown role: " + name);
        }
        return name;
    }
}
