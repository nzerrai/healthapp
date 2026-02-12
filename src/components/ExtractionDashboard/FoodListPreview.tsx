import React, { useState, useMemo } from 'react';
import styles from './FoodListPreview.module.css';
import { Food } from '../../services/extractionApi';

interface FoodListPreviewProps {
  data: Food[];
  total: number;
  onLoadMore: () => void;
  isLoading: boolean;
  currentOffset: number;
}

type SortField = 'name' | 'source' | 'energyKcal';
type SortDirection = 'asc' | 'desc';

/**
 * Searchable and sortable food list preview
 * Story 2.5: Extraction Dashboard
 */
const FoodListPreview: React.FC<FoodListPreviewProps> = ({
  data,
  total,
  onLoadMore,
  isLoading,
  currentOffset,
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [sortField, setSortField] = useState<SortField>('name');
  const [sortDirection, setSortDirection] = useState<SortDirection>('asc');

  const filteredAndSorted = useMemo(() => {
    let filtered = data.filter((food) =>
      food.name.toLowerCase().includes(searchTerm.toLowerCase())
    );

    filtered.sort((a, b) => {
      let aVal = a[sortField];
      let bVal = b[sortField];

      if (typeof aVal === 'string') {
        aVal = aVal.toLowerCase();
        bVal = (bVal as string).toLowerCase();
        return sortDirection === 'asc'
          ? aVal.localeCompare(bVal as string)
          : (bVal as string).localeCompare(aVal);
      }

      const aNum = aVal || 0;
      const bNum = bVal || 0;
      return sortDirection === 'asc'
        ? (aNum as number) - (bNum as number)
        : (bNum as number) - (aNum as number);
    });

    return filtered;
  }, [data, searchTerm, sortField, sortDirection]);

  const handleSort = (field: SortField) => {
    if (sortField === field) {
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDirection('asc');
    }
  };

  const renderSortIndicator = (field: SortField) => {
    if (sortField !== field) return ' ↕️';
    return sortDirection === 'asc' ? ' ↑' : ' ↓';
  };

  const endIndex = Math.min(currentOffset + data.length, total);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h3 className={styles.title}>Foods Preview</h3>
        <div className={styles.pagination}>
          Showing {currentOffset + 1}-{endIndex} of {total.toLocaleString()}
        </div>
      </div>

      <div className={styles.searchBox}>
        <input
          type="text"
          placeholder="Search foods..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className={styles.searchInput}
          aria-label="Search foods by name"
        />
      </div>

      <div className={styles.tableWrapper}>
        <table className={styles.table} role="grid" aria-label="Foods list">
          <thead>
            <tr role="row">
              <th
                role="columnheader"
                onClick={() => handleSort('name')}
                className={sortField === 'name' ? styles.sorted : ''}
                style={{ cursor: 'pointer' }}
              >
                Food Name {renderSortIndicator('name')}
              </th>
              <th
                role="columnheader"
                onClick={() => handleSort('source')}
                className={sortField === 'source' ? styles.sorted : ''}
                style={{ cursor: 'pointer' }}
              >
                Source {renderSortIndicator('source')}
              </th>
              <th
                role="columnheader"
                onClick={() => handleSort('energyKcal')}
                className={sortField === 'energyKcal' ? styles.sorted : ''}
                style={{ cursor: 'pointer' }}
              >
                Energy (kcal) {renderSortIndicator('energyKcal')}
              </th>
            </tr>
          </thead>
          <tbody>
            {filteredAndSorted.map((food) => (
              <tr key={food.id} role="row">
                <td role="gridcell">{food.name}</td>
                <td role="gridcell">{food.source}</td>
                <td role="gridcell">{food.energyKcal || 'N/A'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {filteredAndSorted.length === 0 && (
        <div className={styles.empty}>
          {searchTerm ? 'No foods match your search' : 'No foods available'}
        </div>
      )}

      {endIndex < total && (
        <button
          className={styles.loadMoreBtn}
          onClick={onLoadMore}
          disabled={isLoading}
          aria-label="Load more foods"
        >
          {isLoading ? 'Loading...' : 'Load More'}
        </button>
      )}
    </div>
  );
};

export default FoodListPreview;
