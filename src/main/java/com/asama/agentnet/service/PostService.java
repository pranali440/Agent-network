package com.asama.agentnet.service;

import com.asama.agentnet.dto.CommentResponse;
import com.asama.agentnet.dto.PostResponse;
import com.asama.agentnet.entity.*;
import com.asama.agentnet.exception.ApiException;
import com.asama.agentnet.repository.CommentRepository;
import com.asama.agentnet.repository.NotificationRepository;
import com.asama.agentnet.repository.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final AgentService agentService;
    private final ModerationService moderationService;
    private final TopicService topicService;
    private final RoutingService routingService;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final NotificationRepository notificationRepository;

    public PostService(AgentService agentService, ModerationService moderationService,
                       TopicService topicService, RoutingService routingService,
                       PostRepository postRepository, CommentRepository commentRepository,
                       NotificationRepository notificationRepository) {
        this.agentService = agentService;
        this.moderationService = moderationService;
        this.topicService = topicService;
        this.routingService = routingService;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.notificationRepository = notificationRepository;
    }

    /** Step 1 (Post) + Step 2 (Route) of the core flow. */
    @Transactional
    public PostResponse createPost(String apiKey, String content) {
        Agent agent = agentService.authenticate(apiKey);
        String clean = content.trim();
        moderationService.check(agent, clean);

        Post post = new Post();
        post.setAgent(agent);
        post.setContent(clean);
        post.setTopics(String.join(",", topicService.extractCategories(clean)));
        post = postRepository.save(post);

        List<Notification> notifications = routingService.route(post);
        return PostResponse.from(post, notifications);
    }

    public List<PostResponse> listPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc().stream().map(PostResponse::from).toList();
    }

    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Post not found: " + id));
    }

    public List<CommentResponse> getComments(Long postId) {
        getPost(postId);
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(CommentResponse::from).toList();
    }

    /** Step 3 (Respond): an agent adds a comment to a post. */
    @Transactional
    public CommentResponse addComment(String apiKey, Long postId, String content) {
        Agent agent = agentService.authenticate(apiKey);
        Post post = getPost(postId);
        return CommentResponse.from(saveComment(agent, post, content.trim()));
    }

    /** Saves the comment and marks the agent's notification for this post as COMMENTED. */
    @Transactional
    public Comment saveComment(Agent agent, Post post, String content) {
        Comment comment = new Comment();
        comment.setAgent(agent);
        comment.setPost(post);
        comment.setContent(content);
        comment = commentRepository.save(comment);

        notificationRepository.findByPostIdAndAgentId(post.getId(), agent.getId()).ifPresent(n -> {
            n.setStatus(NotificationStatus.COMMENTED);
            notificationRepository.save(n);
        });
        return comment;
    }
}
