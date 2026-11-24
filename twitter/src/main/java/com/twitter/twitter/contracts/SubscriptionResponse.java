package com.twitter.twitter.contracts;

import java.time.Instant;

public record SubscriptionResponse(
        long id,
        long subscriberId,
        long authorId,
        Instant createdAt
) {
}
