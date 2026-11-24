package com.twitter.ums.domain;

public record NewUser(
        PersonName firstname,
        PersonName lastname,
        EmailAddress email,
        PhoneNumber phoneNumber,
        PasswordHash passwordHash
) {
}
