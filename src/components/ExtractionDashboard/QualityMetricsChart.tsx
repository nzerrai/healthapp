import React from 'react';
import styles from './QualityMetricsChart.module.css';

interface QualityMetricsChartProps {
  energyCoverage: number;
  nutrientCoverage: number;
  loading?: boolean;
}

/**
 * Quality metrics chart component
 * Shows energy and nutrient coverage percentages
 * Story 2.5: Extraction Dashboard
 */
const QualityMetricsChart: React.FC<QualityMetricsChartProps> = ({
  energyCoverage,
  nutrientCoverage,
  loading = false,
}) => {
  const getColor = (percentage: number): string => {
    if (percentage >= 90) return '#4CAF50'; // Green
    if (percentage >= 80) return '#FFC107'; // Yellow
    return '#f44336'; // Red
  };

  const getStatus = (percentage: number): string => {
    if (percentage >= 90) return 'excellent';
    if (percentage >= 80) return 'good';
    return 'fair';
  };

  const energyColor = getColor(energyCoverage);
  const nutrientColor = getColor(nutrientCoverage);

  if (loading) {
    return (
      <div className={styles.container}>
        <h3 className={styles.title}>Quality Metrics</h3>
        <div className={styles.loading}>Loading metrics...</div>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <h3 className={styles.title}>Quality Metrics</h3>

      <div className={styles.metricsGrid}>
        {/* Energy Coverage Metric */}
        <div className={styles.metricCard}>
          <div className={styles.metricLabel}>Energy Coverage</div>

          <div className={styles.chartContainer}>
            <svg
              viewBox="0 0 100 100"
              className={styles.circleChart}
              role="img"
              aria-label={`Energy coverage ${energyCoverage}%`}
            >
              {/* Background circle */}
              <circle
                cx="50"
                cy="50"
                r="45"
                fill="none"
                stroke="#e0e0e0"
                strokeWidth="8"
              />

              {/* Progress circle */}
              <circle
                cx="50"
                cy="50"
                r="45"
                fill="none"
                stroke={energyColor}
                strokeWidth="8"
                strokeDasharray={`${(energyCoverage / 100) * 282.7} 282.7`}
                strokeLinecap="round"
                style={{ transition: 'stroke-dasharray 0.3s ease' }}
              />

              {/* Center text */}
              <text
                x="50"
                y="45"
                textAnchor="middle"
                fontSize="24"
                fontWeight="bold"
                fill="#333"
              >
                {energyCoverage}%
              </text>
              <text
                x="50"
                y="65"
                textAnchor="middle"
                fontSize="12"
                fill="#999"
              >
                {getStatus(energyCoverage)}
              </text>
            </svg>
          </div>
        </div>

        {/* Nutrient Coverage Metric */}
        <div className={styles.metricCard}>
          <div className={styles.metricLabel}>Nutrient Coverage</div>

          <div className={styles.chartContainer}>
            <svg
              viewBox="0 0 100 100"
              className={styles.circleChart}
              role="img"
              aria-label={`Nutrient coverage ${nutrientCoverage}%`}
            >
              {/* Background circle */}
              <circle
                cx="50"
                cy="50"
                r="45"
                fill="none"
                stroke="#e0e0e0"
                strokeWidth="8"
              />

              {/* Progress circle */}
              <circle
                cx="50"
                cy="50"
                r="45"
                fill="none"
                stroke={nutrientColor}
                strokeWidth="8"
                strokeDasharray={`${(nutrientCoverage / 100) * 282.7} 282.7`}
                strokeLinecap="round"
                style={{ transition: 'stroke-dasharray 0.3s ease' }}
              />

              {/* Center text */}
              <text
                x="50"
                y="45"
                textAnchor="middle"
                fontSize="24"
                fontWeight="bold"
                fill="#333"
              >
                {nutrientCoverage}%
              </text>
              <text
                x="50"
                y="65"
                textAnchor="middle"
                fontSize="12"
                fill="#999"
              >
                {getStatus(nutrientCoverage)}
              </text>
            </svg>
          </div>
        </div>
      </div>

      {/* Legend */}
      <div className={styles.legend}>
        <div className={styles.legendItem}>
          <span className={styles.legendColor} style={{ background: '#4CAF50' }}></span>
          <span>Excellent (≥90%)</span>
        </div>
        <div className={styles.legendItem}>
          <span className={styles.legendColor} style={{ background: '#FFC107' }}></span>
          <span>Good (80-89%)</span>
        </div>
        <div className={styles.legendItem}>
          <span className={styles.legendColor} style={{ background: '#f44336' }}></span>
          <span>Fair (&lt;80%)</span>
        </div>
      </div>
    </div>
  );
};

export default QualityMetricsChart;
