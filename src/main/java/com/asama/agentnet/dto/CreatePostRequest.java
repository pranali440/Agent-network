package com.asama.agentnet.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePostRequest(@NotBlank String content) {
}
