package com.twitter.twitter.service;

import com.twitter.twitter.contracts.AuthorMessageResponse;
import com.twitter.twitter.contracts.DeletedResponse;
import com.twitter.twitter.contracts.FeedItemResponse;
import com.twitter.twitter.contracts.MessageResponse;
import com.twitter.twitter.domain.Message;
import com.twitter.twitter.domain.MsgRepository;
import com.twitter.twitter.domain.UserDto;
import com.twitter.twitter.domain.UsersGateway;
import java.util.List;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class TwitterService {

    private final MsgRepository messages;
    private final UsersGateway users;
    private final FeedAssembler feedAssembler;

    public TwitterService(MsgRepository messages, UsersGateway users, FeedAssembler feedAssembler) {
        this.messages = messages;
        this.users = users;
        this.feedAssembler = feedAssembler;
    }

    public Mono<MessageResponse> createMessage(UserDto caller, String text) {
        AccessPolicy.requireProducerOrAdmin(caller);
        return BlockingIo.call(() -> messages.createMessage(caller.id(), text))
                .map(MessageMapper::toResponse);
    }

    public Mono<MessageResponse> updateMessage(UserDto caller, long messageId, String text) {
        AccessPolicy.requireProducerOrAdmin(caller);
        return BlockingIo.call(() -> editOwnMessage(caller, messageId, text))
                .map(MessageMapper::toResponse);
    }

    public Mono<DeletedResponse> deleteMessage(UserDto caller, long messageId) {
        AccessPolicy.requireProducerOrAdmin(caller);
        return BlockingIo.call(() -> {
            removeMessage(caller, messageId);
            return new DeletedResponse(true);
        });
    }

    public Mono<List<FeedItemResponse>> getFeed(UserDto caller, int limit, Long afterId) {
        AccessPolicy.requireSubscriberLike(caller);
        return BlockingIo.call(() -> messages.findFeed(caller.id(), limit, afterId))
                .flatMap(this::enrichFeed);
    }

    public Mono<List<AuthorMessageResponse>> listByAuthor(UserDto caller, long authorId, int limit) {
        AccessPolicy.requireAnyUserRole(caller);
        return BlockingIo.call(() -> messages.findByAuthor(authorId, limit))
                .map(MessageMapper::toAuthorList);
    }

    private Message editOwnMessage(UserDto caller, long messageId, String text) {
        Message existing = Message.requirePresent(messages.findById(messageId));
        existing.ensureEditableBy(caller);
        return Message.requirePresent(messages.updateMessage(messageId, caller.id(), text));
    }

    private void removeMessage(UserDto caller, long messageId) {
        Message existing = Message.requirePresent(messages.findById(messageId));
        existing.ensureDeletableBy(caller);
        messages.deleteMessage(messageId);
    }

    private Mono<List<FeedItemResponse>> enrichFeed(List<Message> items) {
        List<Long> authorIds = items.stream().map(Message::authorId).distinct().toList();
        return users.getProfiles(authorIds)
                .map(profiles -> feedAssembler.assemble(items, profiles));
    }
}
