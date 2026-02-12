package com.healthapp.domain.service;

import com.healthapp.domain.model.Food;

/**
 * Deduplication strategy that prefers CNF over CoFID over other sources.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
public class CnfPreferenceStrategy implements DeduplicationStrategy {

    private static final String[] PREFERENCE_ORDER = {"CNF", "COFID"};

    @Override
    public Food selectCanonicalFood(Food food1, Food food2) {
        // Determine which food is from CNF, which is from CoFID
        String source1 = food1.getSource() != null ? food1.getSource() : "";
        String source2 = food2.getSource() != null ? food2.getSource() : "";

        // CNF has higher priority
        if ("CNF".equals(source1)) {
            return food1;  // Prefer food1 (CNF)
        }
        if ("CNF".equals(source2)) {
            return food2;  // Prefer food2 (CNF)
        }

        // If both or neither are CNF, prefer CoFID
        if ("COFID".equals(source1)) {
            return food1;
        }
        if ("COFID".equals(source2)) {
            return food2;
        }

        // Fallback: keep first food
        return food1;
    }

    @Override
    public String[] getSourcePreferenceOrder() {
        return PREFERENCE_ORDER;
    }
}
