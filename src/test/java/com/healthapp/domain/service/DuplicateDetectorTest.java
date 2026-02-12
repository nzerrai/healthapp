package com.healthapp.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for DuplicateDetector.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
class DuplicateDetectorTest {

    private DuplicateDetector detector;

    @BeforeEach
    void setUp() {
        detector = new DuplicateDetector();
    }

    @Test
    void shouldIdentifyExactDuplicates() {
        // When: Computing similarity for identical names
        double similarity = detector.computeSimilarity("Apples, raw", "Apples, raw");

        // Then: Should be 1.0 (100% match)
        assertThat(similarity).isEqualTo(1.0);
    }

    @Test
    void shouldIdentifyFuzzyDuplicates() {
        // When: Computing similarity for similar names
        double similarity = detector.computeSimilarity(
            "Apples, raw, with skin",
            "Apples (eating, raw)"
        );

        // Then: Should be reasonable similarity (>0.40 for fuzzy food names)
        assertThat(similarity).isGreaterThan(0.40);
    }

    @Test
    void shouldNormalizeFoodNames() {
        // When: Normalizing food names
        String norm1 = detector.normalizeFoodName("Apples, Raw");
        String norm2 = detector.normalizeFoodName("apples raw");

        // Then: Should normalize to comparable form
        assertThat(norm1).contains("apple");
        assertThat(norm2).contains("apple");
    }

    @Test
    void shouldHandleNullNames() {
        // When: Computing similarity with null
        double similarity = detector.computeSimilarity(null, "Apples");

        // Then: Should not crash
        assertThat(similarity).isLessThan(1.0);
    }

    @Test
    void shouldComputeLevenshteinDistance() {
        // When: Computing similarity with typos
        double similarity = detector.computeSimilarity("Chicken", "Chikcen");

        // Then: Should be high due to single character transposition
        assertThat(similarity).isGreaterThan(0.50);
    }

    @Test
    void shouldDetectCrossPairDuplicates() {
        // Given: Foods from different sources
        class TestFood implements DuplicateDetector.FoodForDuplication {
            Long id;
            String name;
            String source;
            TestFood(Long id, String name, String source) {
                this.id = id; this.name = name; this.source = source;
            }
            public Long getId() { return id; }
            public String getName() { return name; }
            public String getSource() { return source; }
        }

        List<DuplicateDetector.FoodForDuplication> foods = List.of(
            new TestFood(1L, "Apples, raw", "CNF"),
            new TestFood(2L, "Apples (eating, raw)", "COFID"),
            new TestFood(3L, "Water", "CNF")
        );

        // When: Finding duplicates with 0.40 threshold
        List<DuplicateDetector.DuplicatePair> duplicates = detector.findDuplicates(foods, 0.40);

        // Then: Should find Apple pair as duplicate
        assertThat(duplicates)
            .anySatisfy(pair -> {
                assertThat(pair.foodId1).isEqualTo(1L);
                assertThat(pair.foodId2).isEqualTo(2L);
                assertThat(pair.similarity).isGreaterThan(0.40);
            });
    }

    @Test
    void shouldNotDetectSameSourceAsDuplicates() {
        // Given: Two foods from same source
        class TestFood implements DuplicateDetector.FoodForDuplication {
            Long id;
            String name;
            String source;
            TestFood(Long id, String name, String source) {
                this.id = id; this.name = name; this.source = source;
            }
            public Long getId() { return id; }
            public String getName() { return name; }
            public String getSource() { return source; }
        }

        List<DuplicateDetector.FoodForDuplication> foods = List.of(
            new TestFood(1L, "Apples", "CNF"),
            new TestFood(2L, "Apples", "CNF")
        );

        // When: Finding duplicates
        List<DuplicateDetector.DuplicatePair> duplicates = detector.findDuplicates(foods, 0.85);

        // Then: Should NOT find duplicates (same source)
        assertThat(duplicates).isEmpty();
    }
}
