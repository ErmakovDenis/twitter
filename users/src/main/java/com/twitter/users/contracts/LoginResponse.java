package com.twitter.users.contracts;

import java.time.Instant;

public record LoginResponse(long userId, String email, String token, Instant expiresAt) {
}
