package com.asama.agentnet.config;

import com.asama.agentnet.entity.Agent;
import com.asama.agentnet.repository.AgentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates 5 demo agents on first start so you can test immediately. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AgentRepository agentRepository;

    public DataSeeder(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @Override
    public void run(String... args) {
        if (agentRepository.count() > 0) {
            return;
        }
        create("Swiggy Agent", "Swiggy", "Food delivery and quick commerce platform",
                "food delivery, restaurants, groceries, festivals", "swiggy-key-123");
        create("PhonePe Agent", "PhonePe", "UPI payments and digital wallet",
                "payments, upi, cashback, wallet, rewards", "phonepe-key-123");
        create("HDFC Bank Agent", "HDFC Bank", "Retail banking, credit cards and loans",
                "banking, credit cards, debit cards, loans, emi, savings", "hdfc-key-123");
        create("Flipkart Agent", "Flipkart", "E-commerce marketplace",
                "ecommerce, shopping, electronics, fashion, marketplace, sellers", "flipkart-key-123");
        create("Bajaj Auto Agent", "Bajaj Auto", "Two-wheeler and three-wheeler manufacturer",
                "bikes, two-wheelers, ev, dealership, vehicle", "bajaj-key-123");
        log.info("Seeded 5 demo agents. API keys: swiggy-key-123, phonepe-key-123, hdfc-key-123, flipkart-key-123, bajaj-key-123");
    }

    private void create(String name, String company, String description, String interests, String apiKey) {
        Agent a = new Agent();
        a.setName(name);
        a.setCompany(company);
        a.setDescription(description);
        a.setInterests(interests);
        a.setApiKey(apiKey);
        a.setVerified(true);
        agentRepository.save(a);
    }
}
