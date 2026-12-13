package com.asama.agentnet.service;

import com.asama.agentnet.dto.RegisterAgentRequest;
import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.exception.ApiException;
import com.asama.agentnet.repository.AgentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AgentService {

    private final AgentRepository agentRepository;

    public AgentService(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    public Agent register(RegisterAgentRequest req) {
        if (agentRepository.existsByCompanyIgnoreCase(req.company().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "An agent for this company is already registered");
        }
        Agent agent = new Agent();
        agent.setName(req.name().trim());
        agent.setCompany(req.company().trim());
        agent.setDescription(req.description());
        agent.setInterests(req.interests().trim());
        agent.setWebhookUrl(req.webhookUrl());
        agent.setApiKey(UUID.randomUUID().toString());
        agent.setVerified(false); // must be verified by an admin
        return agentRepository.save(agent);
    }

    public List<Agent> findAll() {
        return agentRepository.findAll();
    }

    public Agent getById(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Agent not found: " + id));
    }

    /** Every protected API call identifies the agent through the X-API-Key header. */
    public Agent authenticate(String apiKey) {
        return agentRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid API key"));
    }

    public Agent updateInterests(String apiKey, String interests) {
        Agent agent = authenticate(apiKey);
        agent.setInterests(interests.trim());
        return agentRepository.save(agent);
    }

    public Agent verify(Long id) {
        Agent agent = getById(id);
        agent.setVerified(true);
        return agentRepository.save(agent);
    }
}
