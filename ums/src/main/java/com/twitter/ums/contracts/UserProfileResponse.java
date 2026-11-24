package com.twitter.ums.contracts;

import java.time.Instant;
import java.util.List;

public record UserProfileResponse(
        long id,
        String firstname,
        String lastname,
        String email,
        String phone_number,
        List<String> roles,
        Instant created_at,
        Instant updated_at,
        SessionResponse lastSession
) {
}
