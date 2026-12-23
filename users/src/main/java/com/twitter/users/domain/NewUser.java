package com.twitter.users.domain;

public record NewUser(
        PersonName firstname,
        PersonName lastname,
        EmailAddress email,
        PhoneNumber phoneNumber,
        PasswordHash passwordHash
) {
}
