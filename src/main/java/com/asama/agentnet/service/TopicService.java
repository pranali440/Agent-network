package com.asama.agentnet.service;

import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Turns free text into "topics" (categories) using a keyword dictionary,
 * and knows which topics are related to each other
 * (e.g. a food-delivery offer is relevant to payments and cards).
 *
 * In production this would be replaced/augmented by an LLM + embeddings (see DESIGN.md).
 */
@Service
public class TopicService {

    private static final Map<String, Set<String>> KEYWORDS = new LinkedHashMap<>();
    private static final Map<String, Set<String>> RELATED = new HashMap<>();

    private static Set<String> setOf(String... v) {
        return new HashSet<>(Arrays.asList(v));
    }

    static {
        KEYWORDS.put("food", setOf("food", "delivery", "deliveries", "restaurant", "meal", "order",
                "dining", "grocery", "groceries", "swiggy", "zomato"));
        KEYWORDS.put("payments", setOf("pay", "payment", "upi", "wallet", "cashback", "checkout",
                "transaction", "phonepe", "paytm", "gpay"));
        KEYWORDS.put("cards", setOf("card", "credit", "debit", "emi"));
        KEYWORDS.put("banking", setOf("bank", "banking", "netbanking", "loan", "interest", "saving",
                "savings", "account", "deposit", "mortgage", "insurance", "finance"));
        KEYWORDS.put("shopping", setOf("shopping", "ecommerce", "retail", "electronics", "fashion",
                "flipkart", "amazon", "product", "seller", "marketplace"));
        KEYWORDS.put("offers", setOf("off", "discount", "offer", "sale", "deal", "coupon"));
        KEYWORDS.put("festival", setOf("diwali", "holi", "eid", "christmas", "festival", "festive",
                "navratri", "dussehra"));
        KEYWORDS.put("auto", setOf("bike", "car", "vehicle", "scooter", "motorcycle", "ev", "electric",
                "automobile", "dealership", "wheeler", "auto"));
        KEYWORDS.put("travel", setOf("travel", "flight", "hotel", "booking", "trip", "tourism", "airline"));
        KEYWORDS.put("tech", setOf("ai", "software", "app", "cloud", "api", "startup", "technology"));

        // post topic -> topics of OTHER agents who would also care
        RELATED.put("food", setOf("payments", "cards"));
        RELATED.put("offers", setOf("payments", "cards"));
        RELATED.put("shopping", setOf("payments", "cards", "offers"));
        RELATED.put("travel", setOf("payments", "cards"));
        RELATED.put("auto", setOf("banking", "payments"));
        RELATED.put("payments", setOf("banking", "cards"));
        RELATED.put("cards", setOf("banking", "payments"));
        RELATED.put("banking", setOf("cards", "payments"));
    }

    /** lower-cases, splits into words and adds simple singular forms (cards -> card). */
    public Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) {
            return tokens;
        }
        for (String t : text.toLowerCase().split("[^a-z0-9]+")) {
            if (t.isBlank()) {
                continue;
            }
            tokens.add(t);
            if (t.endsWith("ies") && t.length() > 4) {
                tokens.add(t.substring(0, t.length() - 3) + "y");
            } else if (t.endsWith("s") && t.length() > 3) {
                tokens.add(t.substring(0, t.length() - 1));
            }
        }
        return tokens;
    }

    public Set<String> extractCategories(String text) {
        Set<String> tokens = tokenize(text);
        Set<String> categories = new LinkedHashSet<>();
        for (Map.Entry<String, Set<String>> e : KEYWORDS.entrySet()) {
            for (String keyword : e.getValue()) {
                if (tokens.contains(keyword)) {
                    categories.add(e.getKey());
                    break;
                }
            }
        }
        return categories;
    }

    public Set<String> related(String category) {
        return RELATED.getOrDefault(category, Collections.emptySet());
    }
}
