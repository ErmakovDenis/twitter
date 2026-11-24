package com.twitter.twitter.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.twitter.twitter.contracts.ApiResponse;
import com.twitter.twitter.domain.UserBrief;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.domain.UsersGateway;
import com.twitter.twitter.exception.NotFoundException;
import com.twitter.twitter.exception.UnauthorizedException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class HttpUsersGateway implements UsersGateway {

    private final WebClient usersWebClient;

    public HttpUsersGateway(WebClient usersWebClient) {
        this.usersWebClient = usersWebClient;
    }

    @Override
    public Mono<UserDto> resolveCaller(long sessionId) {
        return usersWebClient.get()
                .uri("/api/v1/sessions/{id}/user", sessionId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<UserProfilePayload>>() {})
                .map(response -> requireUser(response, false))
                .onErrorMap(WebClientResponseException.class, exception -> UnauthorizedException.invalidSession())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<UserDto> getUserWithRoles(long userId) {
        return usersWebClient.get()
                .uri("/api/v1/users/{id}", userId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<UserProfilePayload>>() {})
                .map(response -> requireUser(response, true))
                .onErrorMap(WebClientResponseException.class, exception -> new NotFoundException("user not found"))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Map<Long, UserBrief>> getProfiles(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Mono.just(Map.of());
        }
        String joined = ids.stream().distinct().map(String::valueOf).collect(Collectors.joining(","));
        return usersWebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/users").queryParam("ids", joined).build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<List<UserBriefPayload>>>() {})
                .map(response -> {
                    if (response == null || response.code() != 200 || response.data() == null) {
                        return Map.<Long, UserBrief>of();
                    }
                    return response.data().stream()
                            .collect(Collectors.toMap(
                                    UserBriefPayload::id,
                                    item -> new UserBrief(item.id(), item.firstname(), item.lastname())
                            ));
                })
                .onErrorReturn(Map.of())
                .subscribeOn(Schedulers.boundedElastic());
    }

    private UserDto requireUser(ApiResponse<UserProfilePayload> response, boolean notFoundAsMissingUser) {
        if (response == null || response.data() == null || response.code() != 200) {
            if (notFoundAsMissingUser) {
                throw new NotFoundException("user not found");
            }
            throw UnauthorizedException.invalidSession();
        }
        UserProfilePayload data = response.data();
        List<String> roles = data.roles() == null ? List.of() : data.roles();
        return new UserDto(data.id(), data.firstname(), data.lastname(), roles);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfilePayload(
            long id,
            String firstname,
            String lastname,
            List<String> roles
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserBriefPayload(long id, String firstname, String lastname) {
    }
}
