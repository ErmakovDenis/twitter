package com.twitter.twitter.service;

import com.twitter.twitter.contracts.FeedItemResponse;
import com.twitter.twitter.domain.Message;
import com.twitter.twitter.domain.UserBrief;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FeedAssembler {

    public List<FeedItemResponse> assemble(List<Message> messages, Map<Long, UserBrief> profiles) {
        return messages.stream()
                .map(message -> toItem(message, profiles))
                .toList();
    }

    private FeedItemResponse toItem(Message message, Map<Long, UserBrief> profiles) {
        UserBrief brief = profiles.get(message.authorId());
        String name = brief == null ? ("user#" + message.authorId()) : brief.displayName();
        return new FeedItemResponse(
                message.id(),
                new FeedItemResponse.AuthorRef(message.authorId(), name),
                message.text(),
                message.createdAt()
        );
    }
}
