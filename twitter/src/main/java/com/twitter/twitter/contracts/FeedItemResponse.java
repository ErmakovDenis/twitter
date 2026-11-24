package com.twitter.twitter.contracts;

import java.time.Instant;

public record FeedItemResponse(
        long id,
        AuthorRef author,
        String text,
        Instant createdAt
) {
    public record AuthorRef(long id, String name) {
    }
}
