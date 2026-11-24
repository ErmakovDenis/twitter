package com.twitter.twitter.contracts;

import java.time.Instant;

public record SubscriberResponse(long subscriberId, String name, Instant createdAt) {
}
