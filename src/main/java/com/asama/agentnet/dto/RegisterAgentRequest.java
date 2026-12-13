package com.asama.agentnet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterAgentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String company,
        @Size(max = 1000) String description,
        @NotBlank @Size(max = 1000) String interests,
        String webhookUrl) {
}
