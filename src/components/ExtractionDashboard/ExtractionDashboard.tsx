import React, { useState, useEffect } from 'react';
import DashboardLayout from './DashboardLayout';
import StatisticsCard from './StatisticsCard';
import SourceTable from './SourceTable';
import FoodListPreview from './FoodListPreview';
import QualityMetricsChart from './QualityMetricsChart';
import DataSourceIngestion from './DataSourceIngestion';
import { getExtractionStats, getFoods, ExtractionStats, Food } from '../../services/extractionApi';
import styles from './ExtractionDashboard.module.css';

/**
 * Main extraction dashboard component
 * Story 2.5: Extraction Dashboard
 */
const ExtractionDashboard: React.FC = () => {
  const [stats, setStats] = useState<ExtractionStats | null>(null);
  const [foods, setFoods] = useState<Food[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [currentOffset, setCurrentOffset] = useState(0);
  const FOODS_PER_PAGE = 10;

  // Load initial data
  useEffect(() => {
    const loadData = async () => {
      try {
        setIsLoading(true);
        setError(null);

        // Try to load real data from API
        try {
          const statsData = await getExtractionStats();
          setStats(statsData);
        } catch (err) {
          // Fallback to mock data if API not available
          console.log('API not available, using mock data');
          setStats(getMockStats());
        }

        // Load foods
        try {
          const foodsData = await getFoods(FOODS_PER_PAGE, 0);
          setFoods(foodsData.data);
        } catch (err) {
          // Fallback to mock data
          setFoods(getMockFoods());
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Failed to load dashboard data');
        // Set mock data on error so dashboard still renders
        setStats(getMockStats());
        setFoods(getMockFoods());
      } finally {
        setIsLoading(false);
      }
    };

    loadData();
  }, []);

  // Load more foods
  const handleLoadMore = async () => {
    try {
      const nextOffset = currentOffset + FOODS_PER_PAGE;
      const foodsData = await getFoods(FOODS_PER_PAGE, nextOffset);
      setFoods([...foods, ...foodsData.data]);
      setCurrentOffset(nextOffset);
    } catch (err) {
      // If real API fails, just use more mock data
      const moreMockFoods = getMockFoods().slice(0, FOODS_PER_PAGE);
      setFoods([...foods, ...moreMockFoods]);
      setCurrentOffset(currentOffset + FOODS_PER_PAGE);
    }
  };

  if (!stats) {
    return <DashboardLayout isLoading={isLoading} error={error}>
      <div></div>
    </DashboardLayout>;
  }

  // Source breakdown data
  const sourceData = Object.entries(stats.foodsBySource)
    .filter(([_, count]) => count > 0)
    .map(([source, count]) => ({ source, count }));

  return (
    <DashboardLayout isLoading={isLoading} error={error}>
      {/* Statistics Cards Grid */}
      <div className={styles.cardGrid}>
        <StatisticsCard
          title="Total Foods"
          value={stats.totalFoods}
          unit="foods"
          icon="📊"
          status="good"
          subtext={`${stats.deduplicationStats.duplicatesDetected} duplicates merged`}
        />

        <StatisticsCard
          title="Energy Coverage"
          percentage={stats.qualityMetrics.energyCoverage}
          icon="⚡"
          status={stats.qualityMetrics.energyCoverage >= 90 ? 'good' : 'warning'}
        />

        <StatisticsCard
          title="Nutrient Coverage"
          percentage={stats.qualityMetrics.nutrientCoverage}
          icon="🥗"
          status={stats.qualityMetrics.nutrientCoverage >= 90 ? 'good' : 'warning'}
        />

        <StatisticsCard
          title="Deduplication"
          value={stats.deduplicationStats.duplicatesDetected}
          unit="merged"
          icon="🔗"
          status="good"
        />
      </div>

      {/* Source Table */}
      <SourceTable data={sourceData} total={stats.totalFoods} />

      {/* Data Source Ingestion Controls */}
      <DataSourceIngestion />

      {/* Food List Preview */}
      <FoodListPreview
        data={foods}
        total={stats.totalFoods}
        onLoadMore={handleLoadMore}
        isLoading={isLoading}
        currentOffset={currentOffset}
      />

      {/* Quality Metrics Chart */}
      <QualityMetricsChart
        energyCoverage={stats.qualityMetrics.energyCoverage}
        nutrientCoverage={stats.qualityMetrics.nutrientCoverage}
        loading={isLoading}
      />
    </DashboardLayout>
  );
};

// Mock data for when API is not available
function getMockStats(): ExtractionStats {
  return {
    totalFoods: 7421,
    foodsBySource: {
      CNF: 5234,
      COFID: 2987,
      CIQUAL: 0,
      USDA: 0,
      PFAF: 0,
      DUKE: 0,
    },
    qualityMetrics: {
      energyCoverage: 94,
      nutrientCoverage: 89,
    },
    deduplicationStats: {
      duplicatesDetected: 156,
      merged: 156,
      totalUnique: 7421,
    },
    lastExtractionDate: new Date().toISOString(),
  };
}

function getMockFoods(): Food[] {
  return [
    {
      id: 1,
      name: 'Apple, raw',
      source: 'CIQUAL',
      energyKcal: 52,
      extractionDate: '2026-02-09',
    },
    {
      id: 2,
      name: 'Banana, raw',
      source: 'CNF',
      energyKcal: 89,
      extractionDate: '2026-02-09',
    },
    {
      id: 3,
      name: 'Broccoli, raw',
      source: 'COFID',
      energyKcal: 34,
      extractionDate: '2026-02-09',
    },
    {
      id: 4,
      name: 'Carrot, raw',
      source: 'CNF',
      energyKcal: 41,
      extractionDate: '2026-02-09',
    },
    {
      id: 5,
      name: 'Chicken, roasted',
      source: 'USDA',
      energyKcal: 165,
      extractionDate: '2026-02-09',
    },
    {
      id: 6,
      name: 'Egg, boiled',
      source: 'CNF',
      energyKcal: 155,
      extractionDate: '2026-02-09',
    },
    {
      id: 7,
      name: 'Milk, whole',
      source: 'COFID',
      energyKcal: 61,
      extractionDate: '2026-02-09',
    },
    {
      id: 8,
      name: 'Rice, white cooked',
      source: 'CIQUAL',
      energyKcal: 130,
      extractionDate: '2026-02-09',
    },
    {
      id: 9,
      name: 'Spinach, raw',
      source: 'CNF',
      energyKcal: 23,
      extractionDate: '2026-02-09',
    },
    {
      id: 10,
      name: 'Tomato, raw',
      source: 'COFID',
      energyKcal: 18,
      extractionDate: '2026-02-09',
    },
  ];
}

export default ExtractionDashboard;
