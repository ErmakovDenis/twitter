package com.twitter.twitter.web;

import com.twitter.twitter.contracts.ApiResponse;
import com.twitter.twitter.contracts.AuthorMessageResponse;
import com.twitter.twitter.contracts.CreateMessageRequest;
import com.twitter.twitter.contracts.DeletedResponse;
import com.twitter.twitter.contracts.FeedItemResponse;
import com.twitter.twitter.contracts.MessageResponse;
import com.twitter.twitter.contracts.UpdateMessageRequest;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.service.TwitterService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class TwitterController {

    private final RequestValidator validator;
    private final TwitterService twitterService;

    public TwitterController(RequestValidator validator, TwitterService twitterService) {
        this.validator = validator;
        this.twitterService = twitterService;
    }

    @PostMapping(value = "/messages", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ApiResponse<MessageResponse>> create(
            ServerWebExchange exchange,
            @RequestBody CreateMessageRequest request
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return twitterService.createMessage(caller, validator.validateText(request))
                .map(ApiResponse::created);
    }

    @PutMapping(value = "/messages/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ApiResponse<MessageResponse>> update(
            ServerWebExchange exchange,
            @PathVariable long id,
            @RequestBody UpdateMessageRequest request
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return twitterService.updateMessage(caller, validator.validateId(id), validator.validateText(request))
                .map(ApiResponse::ok);
    }

    @DeleteMapping("/messages/{id}")
    public Mono<ApiResponse<DeletedResponse>> delete(
            ServerWebExchange exchange,
            @PathVariable long id
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return twitterService.deleteMessage(caller, validator.validateId(id))
                .map(ApiResponse::ok);
    }

    @GetMapping("/messages/feed")
    public Mono<ApiResponse<List<FeedItemResponse>>> feed(
            ServerWebExchange exchange,
            @RequestParam(value = "limit", required = false) Integer limit,
            @RequestParam(value = "afterId", required = false) Long afterId
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return twitterService.getFeed(caller, validator.validateLimit(limit), validator.validateAfterId(afterId))
                .map(ApiResponse::ok);
    }

    @GetMapping("/messages")
    public Mono<ApiResponse<List<AuthorMessageResponse>>> byAuthor(
            ServerWebExchange exchange,
            @RequestParam("authorId") long authorId,
            @RequestParam(value = "limit", required = false) Integer limit
    ) {
        UserDto caller = SessionAuthFilter.requireUser(exchange);
        return twitterService.listByAuthor(
                caller,
                validator.validateAuthorId(authorId),
                validator.validateLimit(limit)
        ).map(ApiResponse::ok);
    }
}
