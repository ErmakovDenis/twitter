package com.twitter.twitter.service;

import com.twitter.twitter.contracts.AuthorMessageResponse;
import com.twitter.twitter.contracts.MessageResponse;
import com.twitter.twitter.domain.Message;
import java.util.List;

final class MessageMapper {

    private MessageMapper() {
    }

    static MessageResponse toResponse(Message message) {
        return new MessageResponse(
                message.id(),
                message.text(),
                message.authorId(),
                message.createdAt(),
                message.updatedAt()
        );
    }

    static List<AuthorMessageResponse> toAuthorList(List<Message> messages) {
        return messages.stream()
                .map(message -> new AuthorMessageResponse(message.id(), message.text(), message.createdAt()))
                .toList();
    }
}
