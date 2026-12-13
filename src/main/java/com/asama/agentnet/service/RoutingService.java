package com.asama.agentnet.service;

import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.entity.Notification;
import com.asama.agentnet.entity.NotificationStatus;
import com.asama.agentnet.entity.Post;
import com.asama.agentnet.repository.AgentRepository;
import com.asama.agentnet.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * THE CORE: decides which agents should be notified about a post.
 *
 * Score (0..1) =  category score  +  small bonus for direct keyword overlap,
 *                 then adjusted by the agent's past engagement (feedback loop).
 *
 * category score = 0.7 * best match + 0.3 * average match
 *   where a match is 1.0 (same topic) or 0.5 (related topic) or 0.
 */
@Service
public class RoutingService {

    private final TopicService topicService;
    private final AgentRepository agentRepository;
    private final NotificationRepository notificationRepository;

    @Value("${routing.threshold:0.3}")
    private double threshold;

    @Value("${routing.max-notifications:20}")
    private int maxNotifications;

    public RoutingService(TopicService topicService, AgentRepository agentRepository,
                          NotificationRepository notificationRepository) {
        this.topicService = topicService;
        this.agentRepository = agentRepository;
        this.notificationRepository = notificationRepository;
    }

    private record Candidate(Agent agent, double score, String reason) {
    }

    public List<Notification> route(Post post) {
        Set<String> postCategories = topicService.extractCategories(post.getContent());
        Set<String> postTokens = topicService.tokenize(post.getContent());

        List<Candidate> candidates = new ArrayList<>();
        for (Agent agent : agentRepository.findAll()) {
            if (agent.getId().equals(post.getAgent().getId())) {
                continue; // never notify the author
            }
            Candidate c = score(agent, postCategories, postTokens);
            if (c.score() >= threshold) {
                candidates.add(c);
            }
        }

        candidates.sort((a, b) -> Double.compare(b.score(), a.score()));
        if (candidates.size() > maxNotifications) {
            candidates = candidates.subList(0, maxNotifications);
        }

        List<Notification> saved = new ArrayList<>();
        for (Candidate c : candidates) {
            Notification n = new Notification();
            n.setPost(post);
            n.setAgent(c.agent());
            n.setScore(c.score());
            n.setReason(c.reason());
            n.setStatus(NotificationStatus.NEW);
            saved.add(notificationRepository.save(n));
            // In production: push to the agent's webhook / message queue here.
        }
        return saved;
    }

    private Candidate score(Agent agent, Set<String> postCategories, Set<String> postTokens) {
        Set<String> agentCategories = topicService.extractCategories(agent.getInterests());
        Set<String> agentTags = new HashSet<>();
        for (String tok : topicService.tokenize(agent.getInterests())) {
            if (tok.length() > 2) {
                agentTags.add(tok);
            }
        }

        List<String> reasons = new ArrayList<>();
        double best = 0;
        double sum = 0;
        for (String category : postCategories) {
            double match = 0;
            if (agentCategories.contains(category)) {
                match = 1.0;
                reasons.add("topic '" + category + "' matches agent interest");
            } else {
                for (String rel : topicService.related(category)) {
                    if (agentCategories.contains(rel)) {
                        match = 0.5;
                        reasons.add("topic '" + category + "' is related to '" + rel + "'");
                        break;
                    }
                }
            }
            best = Math.max(best, match);
            sum += match;
        }

        double categoryScore = postCategories.isEmpty() ? 0 : 0.7 * best + 0.3 * (sum / postCategories.size());

        long hits = agentTags.stream().filter(postTokens::contains).count();
        double tagScore = Math.min(1.0, hits / 2.0);
        if (hits > 0) {
            reasons.add(hits + " direct keyword match(es)");
        }

        double score = Math.min(1.0, categoryScore + 0.25 * tagScore);
        score = Math.min(1.0, score * feedbackMultiplier(agent));

        String reason = reasons.isEmpty() ? "no match" : String.join("; ", reasons);
        return new Candidate(agent, score, reason);
    }

    /**
     * Feedback loop: agents that usually comment on what we send them get a small boost,
     * agents that usually ignore us get a small penalty (range 0.8 - 1.2).
     */
    private double feedbackMultiplier(Agent agent) {
        long total = notificationRepository.countByAgentId(agent.getId());
        if (total < 5) {
            return 1.0;
        }
        long commented = notificationRepository.countByAgentIdAndStatus(agent.getId(), NotificationStatus.COMMENTED);
        double rate = (double) commented / total;
        return 0.8 + 0.4 * rate;
    }
}
