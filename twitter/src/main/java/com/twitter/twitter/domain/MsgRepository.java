package com.twitter.twitter.domain;

import java.util.List;
import java.util.Optional;

public interface MsgRepository {

    Message createMessage(long authorId, String text);

    Optional<Message> findById(long id);

    Optional<Message> updateMessage(long id, long authorId, String text);

    int deleteMessage(long id);

    List<Message> findByAuthor(long authorId, int limit);

    List<Message> findFeed(long subscriberId, int limit, Long afterId);

    Optional<Subscription> createSubscription(long subscriberId, long authorId);

    int deleteSubscription(long subscriberId, long authorId);

    List<Subscription> findAuthorsBySubscriber(long subscriberId);

    List<Subscription> findSubscribers(long authorId, int limit);
}
