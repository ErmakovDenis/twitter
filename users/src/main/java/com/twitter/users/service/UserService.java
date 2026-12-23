package com.twitter.users.service;

import com.twitter.users.contracts.LoginResponse;
import com.twitter.users.contracts.MessageResponse;
import com.twitter.users.contracts.RoleAssignmentResponse;
import com.twitter.users.contracts.RoleResponse;
import com.twitter.users.contracts.UserBriefResponse;
import com.twitter.users.contracts.UserCreatedResponse;
import com.twitter.users.contracts.UserListItem;
import com.twitter.users.contracts.UserMapper;
import com.twitter.users.contracts.UserProfileResponse;
import com.twitter.users.domain.Credentials;
import com.twitter.users.domain.NewUser;
import com.twitter.users.domain.PasswordHasher;
import com.twitter.users.domain.PersonName;
import com.twitter.users.domain.ProfilePatch;
import com.twitter.users.domain.ProfileReplacement;
import com.twitter.users.domain.Registration;
import com.twitter.users.domain.Role;
import com.twitter.users.domain.RoleName;
import com.twitter.users.domain.RoleRepository;
import com.twitter.users.domain.User;
import com.twitter.users.domain.UserRepository;
import com.twitter.users.exception.InvalidCredentialsException;
import com.twitter.users.exception.UnauthorizedException;
import com.twitter.users.exception.UserNotFoundException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordHasher passwords;
    private final UniqueUserPolicy uniqueness;
    private final RoleCatalog catalog;
    private final JwtService jwt;

    public UserService(
            UserRepository users,
            RoleRepository roles,
            PasswordHasher passwords,
            JwtService jwt
    ) {
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
        this.uniqueness = new UniqueUserPolicy(users);
        this.catalog = new RoleCatalog(roles);
        this.jwt = jwt;
    }

    @Transactional
    public UserCreatedResponse register(Registration registration) {
        uniqueness.ensureEmailAvailable(registration.email());
        long id = users.insert(new NewUser(
                registration.firstname(),
                registration.lastname(),
                registration.email(),
                registration.phoneNumber(),
                passwords.hash(registration.password())
        ));
        roles.assign(id, catalog.system(RoleName.GUEST));
        return UserMapper.toCreated(requireUser(id).withRoles(roles.findByUserId(id)));
    }

    public LoginResponse login(Credentials credentials) {
        User user = users.findByEmail(credentials.email()).orElseThrow(InvalidCredentialsException::new);
        if (!user.passwordMatches(credentials.password(), passwords)) {
            throw new InvalidCredentialsException();
        }
        User withRoles = user.withRoles(roles.findByUserId(user.id()));
        JwtService.IssuedToken issued = jwt.issue(withRoles);
        return new LoginResponse(withRoles.id(), withRoles.email().value(), issued.value(), issued.expiresAt());
    }

    public MessageResponse logout(String authorization) {
        jwt.requireUserId(authorization);
        return new MessageResponse("logged out");
    }

    public UserProfileResponse me(String authorization) {
        return details(requireCaller(authorization).id());
    }

    public List<RoleResponse> listRoles() {
        return roles.findRoles().stream().map(UserMapper::toRole).toList();
    }

    public List<UserListItem> listUsers() {
        List<User> found = users.findUsers();
        Map<Long, List<Role>> grouped = roles.findByUserIds(found.stream().map(User::id).toList());
        return found.stream()
                .map(user -> UserMapper.toListItem(user.withRoles(grouped.getOrDefault(user.id(), List.of()))))
                .toList();
    }

    public UserProfileResponse getUser(long userId) {
        return details(userId);
    }

    public List<UserBriefResponse> profiles(Collection<Long> ids) {
        return users.findByIds(ids).stream().map(UserMapper::toBrief).toList();
    }

    @Transactional
    public UserProfileResponse update(long userId, ProfileReplacement replacement) {
        User user = requireUser(userId);
        uniqueness.ensureEmailAvailable(replacement.email(), user.id());
        List<Role> assigned = catalog.requireAll(replacement.roleNames());
        users.updateProfile(user.replaceProfile(
                replacement.firstname(),
                replacement.lastname(),
                replacement.email(),
                replacement.phoneNumber()
        ));
        roles.replace(user.id(), assigned);
        return details(user.id());
    }

    @Transactional
    public UserProfileResponse patch(long userId, ProfilePatch patch) {
        User user = requireUser(userId);
        if (patch.emailSpecified()) {
            uniqueness.ensureEmailAvailable(patch.email(), user.id());
            users.updateEmail(user.changeEmail(patch.email()));
            user = requireUser(userId);
        }
        if (patch.firstnameSpecified() || patch.lastnameSpecified()) {
            PersonName firstname = patch.firstnameSpecified() ? patch.firstname() : user.firstname();
            PersonName lastname = patch.lastnameSpecified() ? patch.lastname() : user.lastname();
            users.updateNames(user.rename(firstname, lastname));
            user = requireUser(userId);
        }
        if (patch.phoneSpecified()) {
            users.updatePhone(user.changePhone(patch.phoneNumber()));
        }
        return details(userId);
    }

    @Transactional
    public MessageResponse delete(long userId) {
        requireUser(userId);
        users.delete(userId);
        return new MessageResponse("deleted");
    }

    @Transactional
    public RoleAssignmentResponse assignRole(long userId, String roleName, String authorization) {
        requireCaller(authorization).requireAdmin();
        User target = requireUser(userId).withRoles(roles.findByUserId(userId));
        Role role = catalog.require(roleName);
        target.ensureNotAssigned(role);
        roles.assign(target.id(), role);
        return new RoleAssignmentResponse(userId, role.name(), "role assigned");
    }

    @Transactional
    public RoleAssignmentResponse removeRole(long userId, String roleName, String authorization) {
        requireCaller(authorization).requireAdmin();
        User target = requireUser(userId).withRoles(roles.findByUserId(userId));
        Role role = catalog.require(roleName);
        target.ensureAssigned(role);
        roles.revoke(target.id(), role);
        if (roles.findByUserId(target.id()).isEmpty()) {
            roles.assign(target.id(), catalog.system(RoleName.GUEST));
        }
        return new RoleAssignmentResponse(userId, role.name(), "role removed");
    }

    private User requireCaller(String authorization) {
        long userId = jwt.requireUserId(authorization);
        return users.findUser(userId)
                .map(user -> user.withRoles(roles.findByUserId(user.id())))
                .orElseThrow(UnauthorizedException::invalidToken);
    }

    private UserProfileResponse details(long userId) {
        User user = requireUser(userId).withRoles(roles.findByUserId(userId));
        return UserMapper.toProfile(user);
    }

    private User requireUser(long userId) {
        return users.findUser(userId).orElseThrow(UserNotFoundException::new);
    }
}
