package com.healthapp.domain.port.outbound;

/**
 * Port for duplicate detection operations
 */
public interface DuplicateDetectionPort {
    double computeSimilarity(String name1, String name2);
}
