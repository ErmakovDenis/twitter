package com.twitter.users.contracts;

import java.util.List;

public record UserCreatedResponse(
        long id,
        String firstname,
        String lastname,
        String email,
        List<String> roles
) {
}
