package com.twitter.users.contracts;

import java.util.List;

public record UpdateUserRequest(
        String firstname,
        String lastname,
        String email,
        String phone_number,
        List<String> roles
) {
}
