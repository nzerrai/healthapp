/**
 * API client for extraction endpoints
 * Story 2.5: Extraction Dashboard
 */

const API_TIMEOUT = parseInt(process.env.REACT_APP_API_TIMEOUT || '30000', 10);

/**
 * Fetch with timeout wrapper
 */
async function fetchWithTimeout(url: string, options: RequestInit = {}): Promise<Response> {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), API_TIMEOUT);

  try {
    const response = await fetch(url, {
      ...options,
      signal: controller.signal,
    });
    clearTimeout(timeoutId);
    return response;
  } catch (error) {
    clearTimeout(timeoutId);
    throw error;
  }
}

export interface Food {
  id: number;
  name: string;
  source: string;
  energyKcal?: number;
  extractionDate: string;
}

export interface FoodPageResponse {
  data: Food[];
  pagination: {
    total: number;
    limit: number;
    offset: number;
    hasMore: boolean;
  };
}

export interface ExtractionStats {
  totalFoods: number;
  foodsBySource: {
    [key: string]: number;
  };
  qualityMetrics: {
    energyCoverage: number;
    nutrientCoverage: number;
  };
  deduplicationStats: {
    duplicatesDetected: number;
    merged: number;
    totalUnique: number;
  };
  lastExtractionDate: string;
}

/**
 * Fetch extraction statistics
 */
export async function getExtractionStats(): Promise<ExtractionStats> {
  try {
    const url = `/api/v1/foods/stats`;
    console.log(`[API] GET ${url}`);

    const response = await fetchWithTimeout(url, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error(`API error: ${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    console.log('[API] Stats loaded successfully:', data.totalFoods, 'foods');
    return data;
  } catch (error) {
    const errorMsg = error instanceof Error ? error.message : 'Unknown error';
    console.error('[API] Failed to fetch extraction stats:', errorMsg);
    throw error;
  }
}

/**
 * Fetch paginated foods list
 */
export async function getFoods(
  limit: number = 10,
  offset: number = 0,
  source?: string
): Promise<FoodPageResponse> {
  try {
    const params = new URLSearchParams();
    params.append('limit', limit.toString());
    params.append('offset', offset.toString());
    if (source) {
      params.append('source', source);
    }

    const url = `/api/v1/foods?${params.toString()}`;
    console.log(`[API] GET ${url}`);

    const response = await fetchWithTimeout(url, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error(`API error: ${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    console.log(`[API] Foods loaded: ${data.data.length} items (total: ${data.pagination.total})`);
    return data;
  } catch (error) {
    const errorMsg = error instanceof Error ? error.message : 'Unknown error';
    console.error('[API] Failed to fetch foods:', errorMsg);
    throw error;
  }
}

export interface JobExecutionResponse {
  jobId: number;
  jobName: string;
  startTime: string;
  status: 'COMPLETED' | 'FAILED' | 'RUNNING';
}

export interface DataSourceJob {
  name: string;
  jobName: string;
  icon: string;
  description: string;
  count: number;
}

/**
 * Trigger a data source ingestion job
 */
export async function triggerDataSourceJob(
  jobName: string,
  source: string
): Promise<JobExecutionResponse> {
  try {
    const url = `/api/admin/jobs/trigger/${jobName}`;
    const params = new URLSearchParams();
    params.append('source', source);

    const fullUrl = `${url}?${params.toString()}`;
    console.log(`[API] POST ${fullUrl}`);

    const response = await fetchWithTimeout(fullUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
    });

    if (!response.ok) {
      const errorText = await response.text();
      console.error(`[API] Response error: ${response.status}`, errorText);
      throw new Error(`API error: ${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    console.log(`[API] Job triggered: ${jobName} - Status: ${data.status}`);
    return data;
  } catch (error) {
    const errorMsg = error instanceof Error ? error.message : 'Unknown error';
    console.error('[API] Failed to trigger job:', errorMsg);
    throw error;
  }
}
