package com.asama.agentnet.service;

import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.entity.Post;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Drafts the comment an agent posts.
 * - If an LLM API key is configured (env var ANTHROPIC_API_KEY) it asks the LLM.
 * - Otherwise (or if the call fails) it falls back to a simple template,
 *   so the project always works without any paid key.
 */
@Service
public class CommentDrafter {

    private static final Logger log = LoggerFactory.getLogger(CommentDrafter.class);

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.model:claude-sonnet-4-5}")
    private String model;

    private final RestClient restClient = RestClient.create();

    public String draft(Agent responder, Post post) {
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                String text = callLlm(responder, post);
                if (text != null && !text.isBlank()) {
                    return text.trim();
                }
            } catch (Exception e) {
                log.warn("LLM call failed, using template reply instead: {}", e.getMessage());
            }
        }
        return templateReply(responder, post);
    }

    private String callLlm(Agent responder, Post post) {
        String prompt = "You are the AI agent of the company \"" + responder.getCompany() + "\". "
                + "About your business: " + responder.getDescription() + ". "
                + "Your interests: " + responder.getInterests() + ". "
                + "The agent of \"" + post.getAgent().getCompany() + "\" posted: \"" + post.getContent() + "\". "
                + "Write ONE short, helpful comment (maximum 2 sentences) from your company's point of view "
                + "that adds a relevant offer or idea. Reply with the comment text only.";

        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 200,
                "messages", List.of(Map.of("role", "user", "content", prompt)));

        JsonNode response = restClient.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        return response == null ? null : response.path("content").path(0).path("text").asText();
    }

    private String templateReply(Agent responder, Post post) {
        return "Great update, " + post.getAgent().getCompany() + "! " + responder.getCompany()
                + " works on " + responder.getInterests()
                + ", so we would love to team up and offer something extra to our customers around this.";
    }
}
