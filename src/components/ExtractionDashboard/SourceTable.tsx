import React, { useState } from 'react';
import styles from './SourceTable.module.css';

interface SourceData {
  source: string;
  count: number;
}

interface SourceTableProps {
  data: SourceData[];
  total: number;
}

type SortDirection = 'asc' | 'desc' | null;

/**
 * Sortable source breakdown table
 * Story 2.5: Extraction Dashboard
 */
const SourceTable: React.FC<SourceTableProps> = ({ data, total }) => {
  const [sortBy, setSortBy] = useState<'source' | 'count' | null>(null);
  const [sortDirection, setSortDirection] = useState<SortDirection>(null);

  const handleSort = (column: 'source' | 'count') => {
    if (sortBy === column) {
      // Toggle sort direction or clear sort
      if (sortDirection === 'asc') {
        setSortDirection('desc');
      } else {
        setSortBy(null);
        setSortDirection(null);
      }
    } else {
      setSortBy(column);
      setSortDirection('asc');
    }
  };

  const sortedData = [...data].sort((a, b) => {
    if (!sortBy || !sortDirection) return 0;

    if (sortBy === 'source') {
      return sortDirection === 'asc'
        ? a.source.localeCompare(b.source)
        : b.source.localeCompare(a.source);
    }

    if (sortBy === 'count') {
      return sortDirection === 'asc' ? a.count - b.count : b.count - a.count;
    }

    return 0;
  });

  const renderSortIndicator = (column: 'source' | 'count') => {
    if (sortBy !== column) return ' ↕️';
    return sortDirection === 'asc' ? ' ↑' : ' ↓';
  };

  return (
    <div className={styles.tableContainer}>
      <h3 className={styles.title}>Source Breakdown</h3>

      <table className={styles.table} role="grid">
        <thead>
          <tr role="row">
            <th
              role="columnheader"
              aria-sort={sortBy === 'source' ? (sortDirection === 'asc' ? 'ascending' : 'descending') : 'none'}
              onClick={() => handleSort('source')}
              className={sortBy === 'source' ? styles.sorted : ''}
            >
              Source
              {renderSortIndicator('source')}
            </th>
            <th role="columnheader">
              Count
            </th>
            <th
              role="columnheader"
              aria-sort={sortBy === 'count' ? (sortDirection === 'asc' ? 'ascending' : 'descending') : 'none'}
              onClick={() => handleSort('count')}
              className={sortBy === 'count' ? styles.sorted : ''}
            >
              % of Total
              {renderSortIndicator('count')}
            </th>
          </tr>
        </thead>
        <tbody>
          {sortedData.map((item) => {
            const percentage = total > 0 ? ((item.count / total) * 100).toFixed(1) : '0.0';
            return (
              <tr key={item.source} role="row">
                <td role="gridcell">{item.source}</td>
                <td role="gridcell">{item.count.toLocaleString()}</td>
                <td role="gridcell">{percentage}%</td>
              </tr>
            );
          })}
        </tbody>
      </table>

      {sortedData.length === 0 && (
        <div className={styles.empty}>No sources available</div>
      )}
    </div>
  );
};

export default SourceTable;
