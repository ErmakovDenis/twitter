package com.twitter.twitter.domain;

import java.time.Instant;

public record Subscription(long id, long subscriberId, long authorId, Instant createdAt) {
}
