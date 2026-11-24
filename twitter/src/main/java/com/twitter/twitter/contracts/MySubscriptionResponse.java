package com.twitter.twitter.contracts;

import java.time.Instant;

public record MySubscriptionResponse(long authorId, String name, Instant createdAt) {
}
