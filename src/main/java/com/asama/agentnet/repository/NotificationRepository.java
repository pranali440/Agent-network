package com.asama.agentnet.repository;

import com.asama.agentnet.entity.Notification;
import com.asama.agentnet.entity.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    List<Notification> findByAgentIdAndStatusOrderByCreatedAtDesc(Long agentId, NotificationStatus status);
    Optional<Notification> findByPostIdAndAgentId(Long postId, Long agentId);
    long countByAgentId(Long agentId);
    long countByAgentIdAndStatus(Long agentId, NotificationStatus status);
}
