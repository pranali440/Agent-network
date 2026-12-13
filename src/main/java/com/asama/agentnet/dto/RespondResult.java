package com.asama.agentnet.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespondResult(boolean engaged, String message, CommentResponse comment) {
}
