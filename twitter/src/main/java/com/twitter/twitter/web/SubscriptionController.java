package com.twitter.twitter.web;

import com.twitter.twitter.contracts.ApiResponse;
import com.twitter.twitter.contracts.DeletedResponse;
import com.twitter.twitter.contracts.MySubscriptionResponse;
import com.twitter.twitter.contracts.SubscribeRequest;
import com.twitter.twitter.contracts.SubscriberResponse;
import com.twitter.twitter.contracts.SubscriptionResponse;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.service.SubscriptionService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class SubscriptionController {

    private final RequestValidator validator;
    private final SubscriptionService subscriptionService;

    public SubscriptionController(RequestValidator validator, SubscriptionService subscriptionService) {
        this.validator = validator;
        this.subscriptionService = subscriptionService;
    }

    @PostMapping(value = "/subscribers", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ApiResponse<SubscriptionResponse>> subscribe(
            ServerWebExchange exchange,
            @RequestBody SubscribeRequest request
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return subscriptionService.subscribe(caller, validator.validateAuthorId(request))
                .map(ApiResponse::created);
    }

    @DeleteMapping("/subscribers/{authorId}")
    public Mono<ApiResponse<DeletedResponse>> unsubscribe(
            ServerWebExchange exchange,
            @PathVariable long authorId
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return subscriptionService.unsubscribe(caller, validator.validateAuthorId(authorId))
                .map(ApiResponse::ok);
    }

    @GetMapping("/subscribers/my")
    public Mono<ApiResponse<List<MySubscriptionResponse>>> my(ServerWebExchange exchange) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return subscriptionService.listMySubscriptions(caller).map(ApiResponse::ok);
    }

    @GetMapping("/subscribers")
    public Mono<ApiResponse<List<SubscriberResponse>>> subscribers(
            ServerWebExchange exchange,
            @RequestParam("authorId") long authorId
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return subscriptionService.listSubscribers(caller, validator.validateAuthorId(authorId))
                .map(ApiResponse::ok);
    }
}
