package com.twitter.twitter.domain;

import java.util.Collection;
import java.util.Map;
import reactor.core.publisher.Mono;

public interface UsersGateway {

    Mono<UserDto> resolveCaller(long sessionId);

    Mono<UserDto> getUserWithRoles(long userId);

    Mono<Map<Long, UserBrief>> getProfiles(Collection<Long> ids);
}
