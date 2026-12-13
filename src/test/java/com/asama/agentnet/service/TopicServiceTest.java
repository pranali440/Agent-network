package com.asama.agentnet.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TopicServiceTest {

    private final TopicService topicService = new TopicService();

    @Test
    void swiggyPostIsFoodOffersFestival() {
        Set<String> cats = topicService.extractCategories("5% off all deliveries on Diwali.");
        assertEquals(Set.of("food", "offers", "festival"), cats);
    }

    @Test
    void agentInterestsAreMappedToCategories() {
        assertTrue(topicService.extractCategories("payments, upi, cashback, wallet").contains("payments"));
        assertTrue(topicService.extractCategories("credit cards, loans, emi").contains("cards"));
        assertTrue(topicService.extractCategories("bikes, two-wheelers, ev").contains("auto"));
    }

    @Test
    void foodIsRelatedToPayments() {
        assertTrue(topicService.related("food").contains("payments"));
    }
}
