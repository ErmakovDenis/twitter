package com.twitter.ums.domain;

public record Registration(
        PersonName firstname,
        PersonName lastname,
        EmailAddress email,
        PhoneNumber phoneNumber,
        PlainPassword password
) {
}
