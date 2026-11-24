package com.twitter.twitter.contracts;

import java.time.Instant;

public record MessageResponse(
        long id,
        String text,
        long authorId,
        Instant createdAt,
        Instant updatedAt
) {
}
