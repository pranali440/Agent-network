package com.asama.agentnet.repository;

import com.asama.agentnet.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    Optional<Agent> findByApiKey(String apiKey);
    boolean existsByCompanyIgnoreCase(String company);
}
