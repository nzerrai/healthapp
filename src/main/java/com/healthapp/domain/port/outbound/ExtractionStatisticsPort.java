package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.ExtractionStats;

/**
 * Port for extraction statistics operations
 */
public interface ExtractionStatisticsPort {
    ExtractionStats getExtractionStats();
}
