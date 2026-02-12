package com.healthapp.domain.model;

import java.time.LocalDateTime;

/**
 * Domain model for tracking duplicate food records across sources.
 * Story 1.5: CNF & CoFID Adapters - AC#2 (Deduplication)
 */
public class DuplicateFood {

    private Long id;
    private Long foodId1;                 // First food ID
    private Long foodId2;                 // Second food ID (typically from different source)
    private Double similarityScore;       // 0.0 to 1.0 (Levenshtein distance normalized)
    private String matchType;             // "EXACT", "FUZZY", "PARTIAL"
    private String reason;                // Why they're considered duplicates
    private Long resolvedFoodId;          // The canonical food ID (after merge)
    private LocalDateTime createdAt;

    public DuplicateFood() {}

    public DuplicateFood(Long foodId1, Long foodId2, Double similarityScore, String matchType, String reason) {
        this.foodId1 = foodId1;
        this.foodId2 = foodId2;
        this.similarityScore = similarityScore;
        this.matchType = matchType;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFoodId1() {
        return foodId1;
    }

    public void setFoodId1(Long foodId1) {
        this.foodId1 = foodId1;
    }

    public Long getFoodId2() {
        return foodId2;
    }

    public void setFoodId2(Long foodId2) {
        this.foodId2 = foodId2;
    }

    public Double getSimilarityScore() {
        return similarityScore;
    }

    public void setSimilarityScore(Double similarityScore) {
        this.similarityScore = similarityScore;
    }

    public String getMatchType() {
        return matchType;
    }

    public void setMatchType(String matchType) {
        this.matchType = matchType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getResolvedFoodId() {
        return resolvedFoodId;
    }

    public void setResolvedFoodId(Long resolvedFoodId) {
        this.resolvedFoodId = resolvedFoodId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
