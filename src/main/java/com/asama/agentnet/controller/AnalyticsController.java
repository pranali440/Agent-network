package com.asama.agentnet.controller;

import com.asama.agentnet.dto.AgentStats;
import com.asama.agentnet.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /** Feedback: notifications received / commented / ignored per agent. */
    @GetMapping("/agents")
    public List<AgentStats> agentStats() {
        return analyticsService.stats();
    }
}
