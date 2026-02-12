package com.healthapp.domain.model;

/**
 * Value object representing the result of a deduplication operation.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
public class DeduplicationResult {

    private final Food mergedFood;           // The canonical food after merge
    private final Double similarityScore;    // Match score (0.0-1.0)
    private final String matchType;          // EXACT, FUZZY, PARTIAL
    private final String reason;             // Human-readable explanation
    private final boolean isDuplicate;       // Whether duplicates were detected

    public DeduplicationResult(Food mergedFood, Double similarityScore, String matchType, String reason, boolean isDuplicate) {
        this.mergedFood = mergedFood;
        this.similarityScore = similarityScore;
        this.matchType = matchType;
        this.reason = reason;
        this.isDuplicate = isDuplicate;
    }

    public Food getMergedFood() {
        return mergedFood;
    }

    public Double getSimilarityScore() {
        return similarityScore;
    }

    public String getMatchType() {
        return matchType;
    }

    public String getReason() {
        return reason;
    }

    public boolean isDuplicate() {
        return isDuplicate;
    }

    @Override
    public String toString() {
        return String.format(
            "DeduplicationResult{food=%s, similarity=%.2f, type=%s, duplicate=%s}",
            mergedFood.getName(), similarityScore, matchType, isDuplicate
        );
    }
}
