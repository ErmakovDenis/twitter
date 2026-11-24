package com.twitter.twitter.service;

import com.twitter.twitter.contracts.DeletedResponse;
import com.twitter.twitter.contracts.MySubscriptionResponse;
import com.twitter.twitter.contracts.SubscriberResponse;
import com.twitter.twitter.contracts.SubscriptionResponse;
import com.twitter.twitter.domain.MsgRepository;
import com.twitter.twitter.domain.RoleName;
import com.twitter.twitter.domain.Subscription;
import com.twitter.twitter.domain.UserBrief;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.domain.UsersGateway;
import com.twitter.twitter.exception.ConflictException;
import com.twitter.twitter.exception.ForbiddenException;
import com.twitter.twitter.exception.NotFoundException;
import com.twitter.twitter.exception.ValidationException;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SubscriptionService {

    private final MsgRepository repository;
    private final UsersGateway users;

    public SubscriptionService(MsgRepository repository, UsersGateway users) {
        this.repository = repository;
        this.users = users;
    }

    public Mono<SubscriptionResponse> subscribe(UserDto caller, long authorId) {
        AccessPolicy.requireSubscriberLike(caller);
        return ensureCanSubscribe(caller, authorId)
                .then(BlockingIo.call(() -> repository.createSubscription(caller.id(), authorId)
                        .orElseThrow(() -> new ConflictException("already subscribed"))))
                .map(this::toResponse);
    }

    public Mono<DeletedResponse> unsubscribe(UserDto caller, long authorId) {
        AccessPolicy.requireSubscriberLike(caller);
        return BlockingIo.call(() -> {
            int deleted = repository.deleteSubscription(caller.id(), authorId);
            if (deleted == 0) {
                throw new NotFoundException("subscription not found");
            }
            return new DeletedResponse(true);
        });
    }

    public Mono<List<MySubscriptionResponse>> listMySubscriptions(UserDto caller) {
        AccessPolicy.requireSubscriberLike(caller);
        return BlockingIo.call(() -> repository.findAuthorsBySubscriber(caller.id()))
                .flatMap(items -> {
                    List<Long> authorIds = items.stream().map(Subscription::authorId).toList();
                    return users.getProfiles(authorIds).map(profiles -> items.stream()
                            .map(item -> new MySubscriptionResponse(
                                    item.authorId(),
                                    nameOf(profiles, item.authorId()),
                                    item.createdAt()
                            ))
                            .toList());
                });
    }

    public Mono<List<SubscriberResponse>> listSubscribers(UserDto caller, long authorId) {
        AccessPolicy.requireProducerOrAdmin(caller);
        ensureOwnsAudience(caller, authorId);
        return BlockingIo.call(() -> repository.findSubscribers(authorId, 20))
                .flatMap(items -> {
                    List<Long> ids = items.stream().map(Subscription::subscriberId).toList();
                    return users.getProfiles(ids).map(profiles -> items.stream()
                            .map(item -> new SubscriberResponse(
                                    item.subscriberId(),
                                    nameOf(profiles, item.subscriberId()),
                                    item.createdAt()
                            ))
                            .toList());
                });
    }

    private Mono<Void> ensureCanSubscribe(UserDto caller, long authorId) {
        if (caller.id() == authorId) {
            return Mono.error(new ValidationException("cannot subscribe to self"));
        }
        return users.getUserWithRoles(authorId)
                .flatMap(author -> {
                    if (!author.hasAnyRole(RoleName.PRODUCER)) {
                        return Mono.error(new ForbiddenException("author is not producer"));
                    }
                    return Mono.empty();
                });
    }

    private void ensureOwnsAudience(UserDto caller, long authorId) {
        boolean admin = caller.hasAnyRole(RoleName.ADMINISTRATOR);
        if (caller.id() != authorId && !admin) {
            throw new ForbiddenException("Forbidden");
        }
    }

    private SubscriptionResponse toResponse(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.id(),
                subscription.subscriberId(),
                subscription.authorId(),
                subscription.createdAt()
        );
    }

    private static String nameOf(Map<Long, UserBrief> profiles, long id) {
        UserBrief brief = profiles.get(id);
        return brief == null ? ("user#" + id) : brief.displayName();
    }
}
