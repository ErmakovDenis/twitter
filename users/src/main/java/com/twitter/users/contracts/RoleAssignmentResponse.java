package com.twitter.users.contracts;

public record RoleAssignmentResponse(long userId, String role, String status) {
}
