import React from 'react';
import styles from './DashboardLayout.module.css';

interface DashboardLayoutProps {
  children: React.ReactNode;
  isLoading?: boolean;
  error?: string | null;
}

/**
 * Dashboard layout wrapper
 * Provides consistent page structure and error handling
 * Story 2.5: Extraction Dashboard
 */
const DashboardLayout: React.FC<DashboardLayoutProps> = ({
  children,
  isLoading = false,
  error = null,
}) => {
  return (
    <div className={styles.pageContainer}>
      {/* Header */}
      <header className={styles.header}>
        <div className={styles.headerContent}>
          <h1 className={styles.pageTitle}>📊 Food Extraction Dashboard</h1>
          <p className={styles.pageSubtitle}>
            Real-time visibility into extracted food data across multiple sources
          </p>
        </div>
      </header>

      {/* Main content */}
      <main className={styles.mainContent} role="main">
        {/* Loading spinner */}
        {isLoading && (
          <div className={styles.loadingSpinner} role="status" aria-live="polite">
            <div className={styles.spinner}></div>
            <p>Loading dashboard data...</p>
          </div>
        )}

        {/* Error alert */}
        {error && (
          <div className={styles.errorAlert} role="alert">
            <span className={styles.errorIcon}>⚠️</span>
            <div>
              <strong>Error:</strong> {error}
            </div>
          </div>
        )}

        {/* Dashboard content */}
        {!isLoading && !error && <div className={styles.dashboardContent}>{children}</div>}

        {/* No data message */}
        {!isLoading && !error && !children && (
          <div className={styles.emptyState}>
            <p>No data available</p>
          </div>
        )}
      </main>

      {/* Footer */}
      <footer className={styles.footer}>
        <p>
          Last updated: <time>{new Date().toLocaleString()}</time>
        </p>
      </footer>
    </div>
  );
};

export default DashboardLayout;
