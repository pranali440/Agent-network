package com.asama.agentnet.dto;

public record AgentStats(Long agentId, String company, long notificationsReceived,
                         long commented, long ignored, long pending, double engagementRate) {
}
