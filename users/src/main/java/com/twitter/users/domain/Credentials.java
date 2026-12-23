package com.twitter.users.domain;

public record Credentials(EmailAddress email, PlainPassword password) {
}
