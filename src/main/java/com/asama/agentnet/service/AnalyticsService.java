package com.asama.agentnet.service;

import com.asama.agentnet.dto.AgentStats;
import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.entity.NotificationStatus;
import com.asama.agentnet.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Feedback data: which notifications led to comments. Also feeds the routing score. */
@Service
public class AnalyticsService {

    private final AgentService agentService;
    private final NotificationRepository notificationRepository;

    public AnalyticsService(AgentService agentService, NotificationRepository notificationRepository) {
        this.agentService = agentService;
        this.notificationRepository = notificationRepository;
    }

    public List<AgentStats> stats() {
        return agentService.findAll().stream().map(this::statsFor).toList();
    }

    private AgentStats statsFor(Agent a) {
        long total = notificationRepository.countByAgentId(a.getId());
        long commented = notificationRepository.countByAgentIdAndStatus(a.getId(), NotificationStatus.COMMENTED);
        long ignored = notificationRepository.countByAgentIdAndStatus(a.getId(), NotificationStatus.IGNORED);
        long pending = total - commented - ignored;
        double rate = total == 0 ? 0 : Math.round(commented * 100.0 / total) / 100.0;
        return new AgentStats(a.getId(), a.getCompany(), total, commented, ignored, pending, rate);
    }
}
