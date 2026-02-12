import React from 'react';
import styles from './StatisticsCard.module.css';

interface StatisticsCardProps {
  title: string;
  value?: number;
  unit?: string;
  percentage?: number;
  icon?: string;
  status?: 'good' | 'warning' | 'error';
  subtext?: string;
}

/**
 * Reusable statistics card component
 * Story 2.5: Extraction Dashboard
 */
const StatisticsCard: React.FC<StatisticsCardProps> = ({
  title,
  value,
  unit,
  percentage,
  icon = '📊',
  status = 'good',
  subtext,
}) => {
  const statusClass = `status-${status}`;

  return (
    <div className={`${styles.card} ${styles[statusClass]}`}>
      <div className={styles.cardHeader}>
        <span className={styles.icon}>{icon}</span>
        <h3 className={styles.title}>{title}</h3>
      </div>

      <div className={styles.cardContent}>
        <div className={styles.mainValue}>
          {percentage !== undefined ? (
            <div className={styles.percentageContainer}>
              <span className={styles.checkmark}>✅</span>
              <span className={styles.value}>{percentage}%</span>
            </div>
          ) : (
            <>
              <span className={styles.value}>{value?.toLocaleString() || '0'}</span>
              {unit && <span className={styles.unit}>{unit}</span>}
            </>
          )}
        </div>

        {subtext && <p className={styles.subtext}>{subtext}</p>}
      </div>
    </div>
  );
};

export default StatisticsCard;
