package com.twitter.users.contracts;

public record RegisterRequest(
        String firstname,
        String lastname,
        String email,
        String phone_number,
        String password
) {
}
