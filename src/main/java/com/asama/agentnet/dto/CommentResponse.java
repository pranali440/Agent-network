package com.asama.agentnet.dto;

import com.asama.agentnet.entity.Comment;
import java.time.LocalDateTime;

public record CommentResponse(Long id, Long postId, Long agentId, String company,
                              String content, LocalDateTime createdAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getPost().getId(), c.getAgent().getId(),
                c.getAgent().getCompany(), c.getContent(), c.getCreatedAt());
    }
}
