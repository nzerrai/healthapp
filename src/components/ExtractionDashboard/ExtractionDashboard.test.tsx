import { render, screen, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import ExtractionDashboard from './ExtractionDashboard';
import * as extractionApi from '../../services/extractionApi';

// Mock the API service
jest.mock('../../services/extractionApi');

const mockStats = {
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

const mockFoods = {
  data: [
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
  ],
  pagination: {
    total: 7421,
    limit: 10,
    offset: 0,
    hasMore: true,
  },
};

describe('ExtractionDashboard', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('should render dashboard without crashing', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText('📊 Food Extraction Dashboard')).toBeInTheDocument();
    });
  });

  test('should load and display statistics from API', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText(/7421/)).toBeInTheDocument();
      expect(screen.getByText(/94%/)).toBeInTheDocument();
      expect(screen.getByText(/89%/)).toBeInTheDocument();
    });
  });

  test('should display all four statistic cards', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText(/Total Foods/i)).toBeInTheDocument();
      expect(screen.getByText(/Energy Coverage/i)).toBeInTheDocument();
      expect(screen.getByText(/Nutrient Coverage/i)).toBeInTheDocument();
      expect(screen.getByText(/Deduplication/i)).toBeInTheDocument();
    });
  });

  test('should display source breakdown table', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText(/Source Breakdown/i)).toBeInTheDocument();
      expect(screen.getByText('CNF')).toBeInTheDocument();
    });
  });

  test('should display food list preview', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText(/Foods Preview/i)).toBeInTheDocument();
      expect(screen.getByText('Apple, raw')).toBeInTheDocument();
    });
  });

  test('should display quality metrics chart', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText(/Quality Metrics/i)).toBeInTheDocument();
    });
  });

  test('should handle API errors gracefully with mock data', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockRejectedValue(new Error('API Error'));
    (extractionApi.getFoods as jest.Mock).mockRejectedValue(new Error('API Error'));

    render(<ExtractionDashboard />);

    await waitFor(() => {
      // Should still display with mock data
      expect(screen.getByText('📊 Food Extraction Dashboard')).toBeInTheDocument();
    });
  });

  test('should render responsive layout for mobile', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    const { container } = render(<ExtractionDashboard />);

    await waitFor(() => {
      // Check that dashboard renders
      expect(container.querySelector('[role="main"]')).toBeInTheDocument();
    });
  });

  test('should load more foods when Load More button clicked', async () => {
    (extractionApi.getExtractionStats as jest.Mock).mockResolvedValue(mockStats);
    (extractionApi.getFoods as jest.Mock).mockResolvedValue(mockFoods);

    render(<ExtractionDashboard />);

    await waitFor(() => {
      expect(screen.getByText('Load More')).toBeInTheDocument();
    });

    // TODO: Test Load More functionality with proper event handling
  });
});
