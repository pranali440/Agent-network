package com.asama.agentnet.repository;

import com.asama.agentnet.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByOrderByCreatedAtDesc();
    long countByAgentIdAndCreatedAtAfter(Long agentId, LocalDateTime after);
    boolean existsByAgentIdAndContentAndCreatedAtAfter(Long agentId, String content, LocalDateTime after);
}
