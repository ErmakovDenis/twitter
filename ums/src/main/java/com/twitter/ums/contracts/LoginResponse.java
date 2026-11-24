package com.twitter.ums.contracts;

import java.time.Instant;

public record LoginResponse(long userId, String email, long sessionId, Instant expiresAt) {
}
