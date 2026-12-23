package com.twitter.users.web;

import com.twitter.users.contracts.AssignRoleRequest;
import com.twitter.users.contracts.LoginRequest;
import com.twitter.users.contracts.PatchUserRequest;
import com.twitter.users.contracts.RegisterRequest;
import com.twitter.users.contracts.UpdateUserRequest;
import com.twitter.users.domain.Credentials;
import com.twitter.users.domain.EmailAddress;
import com.twitter.users.domain.PersonName;
import com.twitter.users.domain.PhoneNumber;
import com.twitter.users.domain.PlainPassword;
import com.twitter.users.domain.PositiveId;
import com.twitter.users.domain.ProfilePatch;
import com.twitter.users.domain.ProfileReplacement;
import com.twitter.users.domain.Registration;
import com.twitter.users.domain.RoleName;
import com.twitter.users.exception.ValidationException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class RequestValidator {

    public Registration validateRegister(RegisterRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        return new Registration(
                PersonName.parse(request.firstname()),
                PersonName.parse(request.lastname()),
                EmailAddress.parse(request.email()),
                PhoneNumber.optional(request.phone_number()),
                PlainPassword.parse(request.password())
        );
    }

    public Credentials validateLogin(LoginRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        return new Credentials(
                EmailAddress.parse(request.email()),
                PlainPassword.forCheck(request.password())
        );
    }

    public ProfileReplacement validateUpdate(UpdateUserRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        if (request.roles() == null || request.roles().isEmpty()) {
            throw new ValidationException("roles are required");
        }
        List<String> roleNames = new ArrayList<>();
        for (String role : request.roles()) {
            roleNames.add(RoleName.normalize(role));
        }
        return new ProfileReplacement(
                PersonName.parse(request.firstname()),
                PersonName.parse(request.lastname()),
                EmailAddress.parse(request.email()),
                PhoneNumber.optional(request.phone_number()),
                List.copyOf(roleNames)
        );
    }

    public ProfilePatch validatePatch(PatchUserRequest request) {
        if (request == null
                || (!request.hasEmail()
                && !request.hasFirstname()
                && !request.hasLastname()
                && !request.hasPhone())) {
            throw new ValidationException("at least one field is required");
        }
        return new ProfilePatch(
                request.hasEmail() ? EmailAddress.parse(request.email()) : null,
                request.hasFirstname() ? PersonName.parse(request.firstname()) : null,
                request.hasLastname() ? PersonName.parse(request.lastname()) : null,
                request.hasPhone() ? PhoneNumber.optional(request.phone_number()) : null,
                request.hasEmail(),
                request.hasFirstname(),
                request.hasLastname(),
                request.hasPhone()
        );
    }

    public String validateRole(AssignRoleRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        return validateRoleName(request.role());
    }

    public String validateRoleName(String role) {
        return RoleName.normalize(role);
    }

    public long validateUserId(long userId) {
        return PositiveId.require(userId);
    }

    public List<Long> validateIds(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("ids query parameter is required");
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                ids.add(PositiveId.require(Long.parseLong(trimmed)));
            } catch (NumberFormatException exception) {
                throw new ValidationException("ids must be comma-separated numbers");
            }
        }
        if (ids.isEmpty()) {
            throw new ValidationException("ids query parameter is required");
        }
        if (ids.size() > 100) {
            throw new ValidationException("too many ids");
        }
        return new ArrayList<>(ids);
    }
}
