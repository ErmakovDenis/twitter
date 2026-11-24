package com.twitter.ums.contracts;

public record RegisterRequest(
        String firstname,
        String lastname,
        String email,
        String phone_number,
        String password
) {
}
