import {useState} from 'react';
import {API_BASE_URL} from '../api/apiConfig';
import {VersionComparisonDto} from '../types/versionComparison';

interface UseVersionComparisonReturn {
  compare: (sourceVersionId: string, targetVersionId: string) => Promise<void>;
  data: VersionComparisonDto | null;
  clear: () => void;
  loading: boolean;
  error: string | null;
}

export const useVersionComparison = (): UseVersionComparisonReturn => {
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [data, setData] = useState<VersionComparisonDto | null>(null);

  const compare = async (sourceVersionId: string, targetVersionId: string): Promise<void> => {
    try {
      setLoading(true);
      setError(null);

      const token = localStorage.getItem('accessToken');
      const response = await fetch(
        `${API_BASE_URL}/api/subject-plan-version/compare?sourceVersionId=${encodeURIComponent(sourceVersionId)}&targetVersionId=${encodeURIComponent(targetVersionId)}`,
        {
          headers: {
            ...(token ? {Authorization: `Bearer ${token}`} : {}),
            'Content-Type': 'application/json',
          },
        }
      );

      if (response.status === 401) {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
        return;
      }

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const result: VersionComparisonDto = await response.json();
      setData(result);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'UNKNOWN_ERROR';
      setError(message);
      console.error('Error comparing versions:', err);
    } finally {
      setLoading(false);
    }
  };

  const clear = () => {
    setData(null);
    setError(null);
  };

  return {
    compare,
    data,
    clear,
    loading,
    error,
  };
};
