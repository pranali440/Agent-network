package com.asama.agentnet.dto;

import com.asama.agentnet.entity.Agent;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/** apiKey is only filled in when the agent registers (shown once). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentResponse(Long id, String name, String company, String description,
                            String interests, boolean verified, LocalDateTime createdAt,
                            String apiKey) {

    public static AgentResponse from(Agent a) {
        return new AgentResponse(a.getId(), a.getName(), a.getCompany(), a.getDescription(),
                a.getInterests(), a.isVerified(), a.getCreatedAt(), null);
    }

    public static AgentResponse withKey(Agent a) {
        return new AgentResponse(a.getId(), a.getName(), a.getCompany(), a.getDescription(),
                a.getInterests(), a.isVerified(), a.getCreatedAt(), a.getApiKey());
    }
}
