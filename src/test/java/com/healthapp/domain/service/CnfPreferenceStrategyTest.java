package com.healthapp.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CnfPreferenceStrategy deduplication strategy.
 * Verifies CNF > CoFID source preference order.
 * Story 1.5: CNF & CoFID Adapters - AC#2, Task 8.4
 */
class CnfPreferenceStrategyTest {

    private CnfPreferenceStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new CnfPreferenceStrategy();
    }

    @Test
    void shouldPreferCnfOverCofid() {
        // When: Comparing CNF vs CoFID foods
        com.healthapp.domain.model.Food cnfFood = new com.healthapp.domain.model.Food();
        cnfFood.setName("Apple");
        cnfFood.setSource("CNF");

        com.healthapp.domain.model.Food cofidFood = new com.healthapp.domain.model.Food();
        cofidFood.setName("Apple");
        cofidFood.setSource("COFID");

        com.healthapp.domain.model.Food canonical = strategy.selectCanonicalFood(cnfFood, cofidFood);

        // Then: Should select CNF as canonical
        assertThat(canonical).isEqualTo(cnfFood);
        assertThat(canonical.getSource()).isEqualTo("CNF");
    }

    @Test
    void shouldPreferCnfEvenIfSecondArgument() {
        // When: CNF is the second argument
        com.healthapp.domain.model.Food cofidFood = new com.healthapp.domain.model.Food();
        cofidFood.setName("Apple");
        cofidFood.setSource("COFID");

        com.healthapp.domain.model.Food cnfFood = new com.healthapp.domain.model.Food();
        cnfFood.setName("Apple");
        cnfFood.setSource("CNF");

        com.healthapp.domain.model.Food canonical = strategy.selectCanonicalFood(cofidFood, cnfFood);

        // Then: Should still select CNF as canonical (order independent)
        assertThat(canonical).isEqualTo(cnfFood);
        assertThat(canonical.getSource()).isEqualTo("CNF");
    }

    @Test
    void shouldPreferenceCofidOverOtherSources() {
        // When: Comparing CoFID vs USDA
        com.healthapp.domain.model.Food cofidFood = new com.healthapp.domain.model.Food();
        cofidFood.setName("Apple");
        cofidFood.setSource("COFID");

        com.healthapp.domain.model.Food usdaFood = new com.healthapp.domain.model.Food();
        usdaFood.setName("Apple");
        usdaFood.setSource("USDA");

        com.healthapp.domain.model.Food canonical = strategy.selectCanonicalFood(cofidFood, usdaFood);

        // Then: Should select CoFID (preference: CNF > CoFID > others)
        assertThat(canonical).isEqualTo(cofidFood);
        assertThat(canonical.getSource()).isEqualTo("COFID");
    }

    @Test
    void shouldReturnSourcePreferenceOrder() {
        // When: Getting source preference order
        String[] preference = strategy.getSourcePreferenceOrder();

        // Then: Should return CNF > CoFID > others
        assertThat(preference).isNotEmpty();
        assertThat(preference[0]).isEqualTo("CNF");
        assertThat(preference[1]).isEqualTo("COFID");
    }

    @Test
    void shouldSelectFirstMatchInPreferenceOrder() {
        // When: Two foods where one is neither CNF nor CoFID
        com.healthapp.domain.model.Food cnfFood = new com.healthapp.domain.model.Food();
        cnfFood.setName("Apple");
        cnfFood.setSource("CNF");

        com.healthapp.domain.model.Food otherFood = new com.healthapp.domain.model.Food();
        otherFood.setName("Apple");
        otherFood.setSource("UNKNOWN");

        com.healthapp.domain.model.Food canonical = strategy.selectCanonicalFood(cnfFood, otherFood);

        // Then: Should select CNF (higher in preference order)
        assertThat(canonical).isEqualTo(cnfFood);
    }
}
