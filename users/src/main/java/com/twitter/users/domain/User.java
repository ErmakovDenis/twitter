package com.twitter.users.domain;

import com.twitter.users.exception.ConflictException;
import com.twitter.users.exception.ForbiddenException;
import java.time.Instant;
import java.util.List;

public final class User {

    private final long id;
    private final PersonName firstname;
    private final PersonName lastname;
    private final EmailAddress email;
    private final PhoneNumber phoneNumber;
    private final PasswordHash passwordHash;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final List<Role> roles;

    private User(
            long id,
            PersonName firstname,
            PersonName lastname,
            EmailAddress email,
            PhoneNumber phoneNumber,
            PasswordHash passwordHash,
            Instant createdAt,
            Instant updatedAt,
            List<Role> roles
    ) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.roles = List.copyOf(roles);
    }

    public static User restore(
            long id,
            PersonName firstname,
            PersonName lastname,
            EmailAddress email,
            PhoneNumber phoneNumber,
            PasswordHash passwordHash,
            Instant createdAt,
            Instant updatedAt,
            List<Role> roles
    ) {
        return new User(id, firstname, lastname, email, phoneNumber, passwordHash, createdAt, updatedAt, roles);
    }

    public long id() {
        return id;
    }

    public PersonName firstname() {
        return firstname;
    }

    public PersonName lastname() {
        return lastname;
    }

    public EmailAddress email() {
        return email;
    }

    public PhoneNumber phoneNumber() {
        return phoneNumber;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public List<Role> roles() {
        return roles;
    }

    public boolean passwordMatches(PlainPassword password, PasswordHasher hasher) {
        return hasher.matches(password, passwordHash);
    }

    public User withRoles(List<Role> assigned) {
        return new User(id, firstname, lastname, email, phoneNumber, passwordHash, createdAt, updatedAt, assigned);
    }

    public User replaceProfile(
            PersonName newFirstname,
            PersonName newLastname,
            EmailAddress newEmail,
            PhoneNumber newPhone
    ) {
        return new User(id, newFirstname, newLastname, newEmail, newPhone, passwordHash, createdAt, updatedAt, roles);
    }

    public User changeEmail(EmailAddress newEmail) {
        return new User(id, firstname, lastname, newEmail, phoneNumber, passwordHash, createdAt, updatedAt, roles);
    }

    public User rename(PersonName newFirstname, PersonName newLastname) {
        return new User(id, newFirstname, newLastname, email, phoneNumber, passwordHash, createdAt, updatedAt, roles);
    }

    public User changePhone(PhoneNumber newPhone) {
        return new User(id, firstname, lastname, email, newPhone, passwordHash, createdAt, updatedAt, roles);
    }

    public boolean hasRole(String name) {
        return roles.stream().anyMatch(role -> role.hasName(name));
    }

    public void requireAdmin() {
        if (!hasRole(RoleName.ADMINISTRATOR)) {
            throw ForbiddenException.adminRequired();
        }
    }

    public void ensureNotAssigned(Role role) {
        if (hasRole(role.name())) {
            throw new ConflictException("role already assigned");
        }
    }

    public void ensureAssigned(Role role) {
        if (!hasRole(role.name())) {
            throw new ConflictException("role is not assigned");
        }
    }

    public List<String> roleNames() {
        return roles.stream().map(Role::name).toList();
    }
}
