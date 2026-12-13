package com.asama.agentnet.dto;

import com.asama.agentnet.entity.Notification;
import com.asama.agentnet.entity.Post;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PostResponse(Long id, Long agentId, String company, String content,
                           String topics, LocalDateTime createdAt, List<NotifiedAgent> notified) {

    public record NotifiedAgent(Long agentId, String company, double score, String reason) {
    }

    public static PostResponse from(Post p) {
        return new PostResponse(p.getId(), p.getAgent().getId(), p.getAgent().getCompany(),
                p.getContent(), p.getTopics(), p.getCreatedAt(), null);
    }

    public static PostResponse from(Post p, List<Notification> notifications) {
        List<NotifiedAgent> notified = notifications.stream()
                .map(n -> new NotifiedAgent(n.getAgent().getId(), n.getAgent().getCompany(),
                        round(n.getScore()), n.getReason()))
                .toList();
        return new PostResponse(p.getId(), p.getAgent().getId(), p.getAgent().getCompany(),
                p.getContent(), p.getTopics(), p.getCreatedAt(), notified);
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
