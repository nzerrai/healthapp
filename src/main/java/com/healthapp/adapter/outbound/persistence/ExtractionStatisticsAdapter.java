package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.inbound.rest.dto.StatisticsDto;
import com.healthapp.domain.model.ExtractionStats;
import com.healthapp.domain.port.outbound.ExtractionStatisticsPort;
import org.springframework.stereotype.Component;

/**
 * Adapter to convert domain statistics to REST DTOs
 */
@Component
public class ExtractionStatisticsAdapter {

    private final ExtractionStatisticsPort extractionStatisticsPort;

    public ExtractionStatisticsAdapter(ExtractionStatisticsPort extractionStatisticsPort) {
        this.extractionStatisticsPort = extractionStatisticsPort;
    }

    public StatisticsDto getStatistics() {
        ExtractionStats stats = extractionStatisticsPort.getExtractionStats();

        // Convert domain quality metrics to DTO
        StatisticsDto.QualityMetrics qualityMetricsDto = new StatisticsDto.QualityMetrics(
                stats.getQualityMetrics().getEnergyCoverage(),
                stats.getQualityMetrics().getNutrientCoverage()
        );

        // Convert domain deduplication stats to DTO
        StatisticsDto.DeduplicationStats deduplicationStatsDto = new StatisticsDto.DeduplicationStats(
                stats.getDeduplicationStats().getDuplicatesDetected(),
                stats.getDeduplicationStats().getMerged(),
                stats.getDeduplicationStats().getTotalUnique()
        );

        return new StatisticsDto(
                stats.getTotalFoods(),
                stats.getFoodsBySource(),
                qualityMetricsDto,
                deduplicationStatsDto,
                stats.getLastExtractionDate()
        );
    }
}
