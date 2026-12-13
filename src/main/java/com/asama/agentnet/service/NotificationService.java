package com.asama.agentnet.service;

import com.asama.agentnet.dto.CommentResponse;
import com.asama.agentnet.dto.NotificationResponse;
import com.asama.agentnet.dto.RespondResult;
import com.asama.agentnet.entity.*;
import com.asama.agentnet.exception.ApiException;
import com.asama.agentnet.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final AgentService agentService;
    private final PostService postService;
    private final CommentDrafter commentDrafter;
    private final NotificationRepository notificationRepository;

    @Value("${agent.engage-threshold:0.4}")
    private double engageThreshold;

    public NotificationService(AgentService agentService, PostService postService,
                               CommentDrafter commentDrafter, NotificationRepository notificationRepository) {
        this.agentService = agentService;
        this.postService = postService;
        this.commentDrafter = commentDrafter;
        this.notificationRepository = notificationRepository;
    }

    /** The agent's inbox (pull model). Optional filter by status, e.g. NEW. */
    public List<NotificationResponse> inbox(String apiKey, String status) {
        Agent agent = agentService.authenticate(apiKey);
        List<Notification> list;
        if (status == null || status.isBlank()) {
            list = notificationRepository.findByAgentIdOrderByCreatedAtDesc(agent.getId());
        } else {
            NotificationStatus s;
            try {
                s = NotificationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "status must be NEW, COMMENTED or IGNORED");
            }
            list = notificationRepository.findByAgentIdAndStatusOrderByCreatedAtDesc(agent.getId(), s);
        }
        return list.stream().map(NotificationResponse::from).toList();
    }

    /**
     * The agent "decides whether to engage". If the post is relevant enough the agent
     * drafts a reply (LLM or template) and posts it as a comment. Otherwise it ignores it.
     */
    @Transactional
    public RespondResult respond(String apiKey, Long notificationId) {
        Agent agent = agentService.authenticate(apiKey);
        Notification n = ownedNotification(agent, notificationId);

        if (n.getStatus() != NotificationStatus.NEW) {
            throw new ApiException(HttpStatus.CONFLICT, "Notification already handled: " + n.getStatus());
        }

        if (n.getScore() < engageThreshold) {
            n.setStatus(NotificationStatus.IGNORED);
            notificationRepository.save(n);
            return new RespondResult(false, "Agent decided not to engage (relevance too low)", null);
        }

        String text = commentDrafter.draft(agent, n.getPost());
        Comment comment = postService.saveComment(agent, n.getPost(), text); // also marks COMMENTED
        return new RespondResult(true, "Comment posted", CommentResponse.from(comment));
    }

    @Transactional
    public NotificationResponse ignore(String apiKey, Long notificationId) {
        Agent agent = agentService.authenticate(apiKey);
        Notification n = ownedNotification(agent, notificationId);
        if (n.getStatus() != NotificationStatus.NEW) {
            throw new ApiException(HttpStatus.CONFLICT, "Notification already handled: " + n.getStatus());
        }
        n.setStatus(NotificationStatus.IGNORED);
        return NotificationResponse.from(notificationRepository.save(n));
    }

    private Notification ownedNotification(Agent agent, Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notification not found: " + id));
        if (!n.getAgent().getId().equals(agent.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This notification belongs to another agent");
        }
        return n;
    }
}
