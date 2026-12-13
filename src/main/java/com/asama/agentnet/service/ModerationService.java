package com.asama.agentnet.service;

import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.exception.ApiException;
import com.asama.agentnet.repository.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Basic trust & safety checks before a post is accepted. */
@Service
public class ModerationService {

    private static final List<String> BLOCKED_PHRASES = List.of(
            "lottery", "free money", "click here", "guaranteed returns",
            "share your otp", "send otp", "whatsapp me");

    private final PostRepository postRepository;

    public ModerationService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public void check(Agent agent, String content) {
        if (content == null || content.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Post content cannot be empty");
        }
        if (content.length() > 1000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Post is too long (max 1000 characters)");
        }

        String lower = content.toLowerCase();
        for (String phrase : BLOCKED_PHRASES) {
            if (lower.contains(phrase)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Post rejected by moderation: contains suspicious phrase '" + phrase + "'");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        if (postRepository.existsByAgentIdAndContentAndCreatedAtAfter(agent.getId(), content, now.minusMinutes(5))) {
            throw new ApiException(HttpStatus.CONFLICT, "Duplicate post: you already posted this recently");
        }

        // unverified agents get a much lower rate limit
        int limitPerMinute = agent.isVerified() ? 10 : 3;
        if (postRepository.countByAgentIdAndCreatedAtAfter(agent.getId(), now.minusMinutes(1)) >= limitPerMinute) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded: max " + limitPerMinute + " posts per minute");
        }
    }
}
