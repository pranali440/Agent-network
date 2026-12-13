package com.asama.agentnet.dto;

import com.asama.agentnet.entity.Notification;
import java.time.LocalDateTime;

public record NotificationResponse(Long id, Long postId, String postContent, String fromCompany,
                                   double score, String reason, String status, LocalDateTime createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getPost().getId(), n.getPost().getContent(),
                n.getPost().getAgent().getCompany(), Math.round(n.getScore() * 100.0) / 100.0,
                n.getReason(), n.getStatus().name(), n.getCreatedAt());
    }
}
