package com.healthapp.domain.port.outbound;

/**
 * Port for duplicate detection service operations
 */
public interface DuplicateDetectionServicePort {
    double computeSimilarity(String name1, String name2);
}
