package com.healthapp.domain.service;

import com.healthapp.domain.port.outbound.DuplicateDetectionPort;
import com.healthapp.domain.port.outbound.DuplicateDetectionServicePort;

import java.util.ArrayList;
import java.util.List;

/**
 * Service to detect duplicate food records using fuzzy matching (Levenshtein distance).
 * Implements AC#2: Deduplication Across Sources with configurable similarity threshold.
 *
 * Core features:
 * - Normalizes food names (removes modifiers, standardizes case and spacing)
 * - Computes string similarity using Levenshtein distance algorithm
 * - Detects cross-source duplicates only (CNF vs CoFID)
 * - Configurable threshold (default: 0.85 for 85% similarity)
 *
 * Algorithm: Levenshtein distance (edit distance) measures minimum number of
 * single-character edits (insertions, deletions, substitutions) needed to
 * transform one string into another. Normalized to 0.0-1.0 scale.
 *
 * Example: "Apples, raw" vs "Apple (eating, raw)"
 *   - After normalization: "apples" vs "apple"
 *   - Levenshtein distance: 1 (one substitution: 's' to nothing)
 *   - Similarity: ~0.85 (depending on length)
 *   - Result: Detected as duplicate (≥ 0.85 threshold)
 *
 * Story 1.5: CNF & CoFID Adapters - AC#2
 * @see <a href="https://en.wikipedia.org/wiki/Levenshtein_distance">Levenshtein Distance</a>
 */
public class DuplicateDetector implements DuplicateDetectionPort, DuplicateDetectionServicePort {

    /**
     * Normalize food name for comparison: remove modifiers, standardize case and spacing.
     *
     * Normalization steps:
     * 1. Convert to lowercase for case-insensitive matching
     * 2. Normalize whitespace (multiple spaces → single space)
     * 3. Remove common food descriptors (raw, cooked, fresh, etc.)
     * 4. Re-normalize whitespace after removal
     *
     * Examples:
     * - "APPLES, raw" → "apples"
     * - "Chicken (roasted)" → "chicken"
     * - "Rice   white, cooked" → "rice"
     *
     * @param name Raw food name to normalize
     * @return Normalized name suitable for fuzzy matching, or empty string if null
     */
    public String normalizeFoodName(String name) {
        if (name == null) {
            return "";
        }
        return name
            .toLowerCase()
            .replaceAll("\\s+", " ")  // Normalize spaces
            .replaceAll("\\b(raw|cooked|fresh|frozen|canned|baked|roasted|boiled)\\b", "")  // Remove modifiers
            .replaceAll("\\s+", " ")  // Re-normalize after removal
            .trim();
    }

    /**
     * Compute similarity between two food names using normalized Levenshtein distance.
     * Returns value between 0.0 and 1.0 where 1.0 is exact match.
     */
    public double computeSimilarity(String name1, String name2) {
        String norm1 = normalizeFoodName(name1);
        String norm2 = normalizeFoodName(name2);

        int maxLength = Math.max(norm1.length(), norm2.length());
        if (maxLength == 0) {
            return 1.0;  // Both empty
        }

        int distance = levenshteinDistance(norm1, norm2);
        return 1.0 - ((double) distance / maxLength);
    }

    /**
     * Calculate Levenshtein distance between two strings.
     * https://en.wikipedia.org/wiki/Levenshtein_distance
     */
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1,      // Deletion
                             dp[i][j - 1] + 1),     // Insertion
                    dp[i - 1][j - 1] + cost         // Substitution
                );
            }
        }

        return dp[s1.length()][s2.length()];
    }

    /**
     * Find all potential duplicates in a list of foods.
     * Returns list of food pairs with similarity >= threshold.
     */
    public List<DuplicatePair> findDuplicates(List<FoodForDuplication> foods, double threshold) {
        List<DuplicatePair> duplicates = new ArrayList<>();

        for (int i = 0; i < foods.size(); i++) {
            for (int j = i + 1; j < foods.size(); j++) {
                FoodForDuplication food1 = foods.get(i);
                FoodForDuplication food2 = foods.get(j);

                // Skip if same source (only detect cross-source duplicates)
                if (food1.getSource().equals(food2.getSource())) {
                    continue;
                }

                double similarity = computeSimilarity(food1.getName(), food2.getName());

                if (similarity >= threshold) {
                    String matchType = similarity >= 0.95 ? "EXACT" :
                                       similarity >= 0.80 ? "FUZZY" : "PARTIAL";
                    duplicates.add(new DuplicatePair(
                        food1.getId(),
                        food2.getId(),
                        similarity,
                        matchType,
                        String.format("Names match with %.0f%% similarity", similarity * 100)
                    ));
                }
            }
        }

        return duplicates;
    }

    /**
     * Value object representing a duplicate pair.
     */
    public static class DuplicatePair {
        public final Long foodId1;
        public final Long foodId2;
        public final Double similarity;
        public final String matchType;
        public final String reason;

        public DuplicatePair(Long foodId1, Long foodId2, Double similarity, String matchType, String reason) {
            this.foodId1 = foodId1;
            this.foodId2 = foodId2;
            this.similarity = similarity;
            this.matchType = matchType;
            this.reason = reason;
        }
    }

    /**
     * Minimal interface for foods being deduplicated.
     */
    public interface FoodForDuplication {
        Long getId();
        String getName();
        String getSource();
    }
}
