package com.twitter.users.contracts;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;

public class PatchUserRequest {

    private String email;
    private String firstname;
    private String lastname;
    private String phone_number;
    private boolean emailSpecified;
    private boolean firstnameSpecified;
    private boolean lastnameSpecified;
    private boolean phoneSpecified;

    @JsonSetter("email")
    public void setEmail(String email) {
        this.email = email;
        this.emailSpecified = true;
    }

    @JsonSetter("firstname")
    public void setFirstname(String firstname) {
        this.firstname = firstname;
        this.firstnameSpecified = true;
    }

    @JsonSetter("lastname")
    public void setLastname(String lastname) {
        this.lastname = lastname;
        this.lastnameSpecified = true;
    }

    @JsonSetter("phone_number")
    public void setPhoneNumber(String phoneNumber) {
        this.phone_number = phoneNumber;
        this.phoneSpecified = true;
    }

    public String email() {
        return email;
    }

    public String firstname() {
        return firstname;
    }

    public String lastname() {
        return lastname;
    }

    public String phone_number() {
        return phone_number;
    }

    @JsonIgnore
    public boolean hasEmail() {
        return emailSpecified;
    }

    @JsonIgnore
    public boolean hasFirstname() {
        return firstnameSpecified;
    }

    @JsonIgnore
    public boolean hasLastname() {
        return lastnameSpecified;
    }

    @JsonIgnore
    public boolean hasPhone() {
        return phoneSpecified;
    }
}
