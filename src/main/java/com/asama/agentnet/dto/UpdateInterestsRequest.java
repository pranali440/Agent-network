package com.asama.agentnet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateInterestsRequest(@NotBlank @Size(max = 1000) String interests) {
}
