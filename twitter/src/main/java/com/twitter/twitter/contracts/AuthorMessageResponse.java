package com.twitter.twitter.contracts;

import java.time.Instant;

public record AuthorMessageResponse(long id, String text, Instant createdAt) {
}
