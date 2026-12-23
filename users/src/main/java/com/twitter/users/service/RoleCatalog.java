package com.twitter.users.service;

import com.twitter.users.domain.Role;
import com.twitter.users.domain.RoleName;
import com.twitter.users.domain.RoleRepository;
import com.twitter.users.exception.ValidationException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RoleCatalog {

    private final RoleRepository roles;

    public RoleCatalog(RoleRepository roles) {
        this.roles = roles;
    }

    public Role require(String rawName) {
        String name = RoleName.normalize(rawName);
        return roles.findByName(name)
                .orElseThrow(() -> new ValidationException("unknown role: " + name));
    }

    public Role system(String name) {
        return roles.findByName(name)
                .orElseThrow(() -> new IllegalStateException("system role missing: " + name));
    }

    public List<Role> requireAll(List<String> names) {
        if (names == null || names.isEmpty()) {
            throw new ValidationException("roles are required");
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String name : names) {
            unique.add(RoleName.normalize(name));
        }
        List<Role> resolved = new ArrayList<>();
        for (String name : unique) {
            resolved.add(require(name));
        }
        return resolved;
    }
}
