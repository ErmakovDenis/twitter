package com.twitter.users.domain;

public record ProfilePatch(
        EmailAddress email,
        PersonName firstname,
        PersonName lastname,
        PhoneNumber phoneNumber,
        boolean emailSpecified,
        boolean firstnameSpecified,
        boolean lastnameSpecified,
        boolean phoneSpecified
) {
}
