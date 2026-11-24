package com.twitter.twitter.web;

import com.twitter.twitter.contracts.CreateMessageRequest;
import com.twitter.twitter.contracts.SubscribeRequest;
import com.twitter.twitter.contracts.UpdateMessageRequest;
import com.twitter.twitter.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class RequestValidator {

    public String validateText(CreateMessageRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        return validateText(request.text());
    }

    public String validateText(UpdateMessageRequest request) {
        if (request == null) {
            throw new ValidationException("request body is required");
        }
        return validateText(request.text());
    }

    public String validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("text is required");
        }
        String normalized = text.trim();
        if (normalized.length() < 1 || normalized.length() > 2000) {
            throw new ValidationException("text must be 1-2000 characters");
        }
        return normalized;
    }

    public long validateId(long id) {
        if (id <= 0) {
            throw new ValidationException("id must be positive");
        }
        return id;
    }

    public long validateAuthorId(SubscribeRequest request) {
        if (request == null || request.authorId() == null) {
            throw new ValidationException("authorId is required");
        }
        return validateId(request.authorId());
    }

    public long validateAuthorId(long authorId) {
        return validateId(authorId);
    }

    public int validateLimit(Integer limit) {
        int value = limit == null ? 20 : limit;
        if (value < 1 || value > 100) {
            throw new ValidationException("limit must be 1-100");
        }
        return value;
    }

    public Long validateAfterId(Long afterId) {
        if (afterId == null) {
            return null;
        }
        if (afterId <= 0) {
            throw new ValidationException("afterId must be positive");
        }
        return afterId;
    }
}
