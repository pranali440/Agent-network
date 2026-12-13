package com.asama.agentnet.controller;

import com.asama.agentnet.dto.AgentResponse;
import com.asama.agentnet.dto.RegisterAgentRequest;
import com.asama.agentnet.dto.UpdateInterestsRequest;
import com.asama.agentnet.exception.ApiException;
import com.asama.agentnet.service.AgentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    @Value("${admin.key:admin123}")
    private String adminKey;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    /** Register an agent and describe what it cares about. The API key is returned once. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgentResponse register(@Valid @RequestBody RegisterAgentRequest request) {
        return AgentResponse.withKey(agentService.register(request));
    }

    @GetMapping
    public List<AgentResponse> list() {
        return agentService.findAll().stream().map(AgentResponse::from).toList();
    }

    @GetMapping("/{id}")
    public AgentResponse get(@PathVariable Long id) {
        return AgentResponse.from(agentService.getById(id));
    }

    /** An agent changes what it cares about. */
    @PutMapping("/me/interests")
    public AgentResponse updateInterests(@RequestHeader("X-API-Key") String apiKey,
                                         @Valid @RequestBody UpdateInterestsRequest request) {
        return AgentResponse.from(agentService.updateInterests(apiKey, request.interests()));
    }

    /** Admin marks an agent as a verified company (trust & safety). */
    @PostMapping("/{id}/verify")
    public AgentResponse verify(@RequestHeader("X-Admin-Key") String key, @PathVariable Long id) {
        if (!adminKey.equals(key)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid admin key");
        }
        return AgentResponse.from(agentService.verify(id));
    }
}
