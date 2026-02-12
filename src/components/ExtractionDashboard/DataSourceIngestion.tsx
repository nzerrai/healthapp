import React, { useState } from 'react';
import styles from './DataSourceIngestion.module.css';
import { triggerDataSourceJob, DataSourceJob } from '../../services/extractionApi';

/**
 * Data Source Ingestion Component
 * Allows users to manually trigger data ingestion jobs for different sources
 */
const DataSourceIngestion: React.FC = () => {
  const [jobStatuses, setJobStatuses] = useState<Record<string, 'idle' | 'loading' | 'success' | 'error'>>({
    USDA: 'idle',
    CIQUAL: 'idle',
    CNF: 'idle',
    COFID: 'idle',
    PFAF: 'idle',
    DUKE: 'idle',
  });

  const [jobMessages, setJobMessages] = useState<Record<string, string>>({});

  const dataSourcesJobs: DataSourceJob[] = [
    {
      name: 'USDA',
      jobName: 'usdaIngestionJob',
      icon: '🇺🇸',
      description: 'USDA FoodData Central - 7,000+ foods with nutrition data',
      count: 0,
    },
    {
      name: 'CIQUAL',
      jobName: 'ciqualIngestionJob',
      icon: '🇫🇷',
      description: 'French food composition database',
      count: 0,
    },
    {
      name: 'CNF',
      jobName: 'processCnfFoodsJob',
      icon: '🇨🇦',
      description: 'Canadian Nutrient File',
      count: 0,
    },
    {
      name: 'COFID',
      jobName: 'processCofidFoodsJob',
      icon: '🇨🇦',
      description: 'Composition of Foods Integrated Dataset',
      count: 0,
    },
    {
      name: 'PFAF',
      jobName: 'pfafIngestionJob',
      icon: '🌿',
      description: 'Plants for a Future - 7,000+ botanical plants',
      count: 0,
    },
    {
      name: 'DUKE',
      jobName: 'dukesIngestionJob',
      icon: '🧪',
      description: "Duke's Phytochemical Database - bioactive compounds",
      count: 0,
    },
  ];

  const handleTriggerJob = async (job: DataSourceJob) => {
    setJobStatuses(prev => ({ ...prev, [job.name]: 'loading' }));
    setJobMessages(prev => ({ ...prev, [job.name]: 'Starting ingestion...' }));

    try {
      const result = await triggerDataSourceJob(job.jobName, job.name);

      if (result.status === 'COMPLETED') {
        setJobStatuses(prev => ({ ...prev, [job.name]: 'success' }));
        setJobMessages(prev => ({
          ...prev,
          [job.name]: `✅ Completed - Job ${result.jobId}`
        }));
      } else if (result.status === 'FAILED') {
        setJobStatuses(prev => ({ ...prev, [job.name]: 'error' }));
        setJobMessages(prev => ({
          ...prev,
          [job.name]: `❌ Failed - Job ${result.jobId}`
        }));
      } else {
        setJobStatuses(prev => ({ ...prev, [job.name]: 'loading' }));
        setJobMessages(prev => ({
          ...prev,
          [job.name]: `⏳ In Progress - Job ${result.jobId}`
        }));
      }

      // Reset status after 5 seconds for non-completed jobs
      setTimeout(() => {
        setJobStatuses(prev => ({ ...prev, [job.name]: 'idle' }));
      }, 5000);
    } catch (error) {
      setJobStatuses(prev => ({ ...prev, [job.name]: 'error' }));
      setJobMessages(prev => ({
        ...prev,
        [job.name]: `Error: ${error instanceof Error ? error.message : 'Unknown error'}`
      }));

      setTimeout(() => {
        setJobStatuses(prev => ({ ...prev, [job.name]: 'idle' }));
      }, 5000);
    }
  };

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h2>📥 Data Source Ingestion</h2>
        <p>Trigger data ingestion jobs for each source</p>
      </div>

      <div className={styles.grid}>
        {dataSourcesJobs.map(job => (
          <div key={job.name} className={styles.sourceCard}>
            <div className={styles.icon}>{job.icon}</div>
            <h3>{job.name}</h3>
            <p className={styles.description}>{job.description}</p>

            <button
              className={`${styles.button} ${styles[jobStatuses[job.name]]}`}
              onClick={() => handleTriggerJob(job)}
              disabled={jobStatuses[job.name] === 'loading'}
            >
              {jobStatuses[job.name] === 'loading' ? (
                <>⏳ Loading...</>
              ) : jobStatuses[job.name] === 'success' ? (
                <>✅ Success</>
              ) : jobStatuses[job.name] === 'error' ? (
                <>❌ Error</>
              ) : (
                <>▶ Start Ingestion</>
              )}
            </button>

            {jobMessages[job.name] && (
              <p className={styles.message}>{jobMessages[job.name]}</p>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};

export default DataSourceIngestion;
