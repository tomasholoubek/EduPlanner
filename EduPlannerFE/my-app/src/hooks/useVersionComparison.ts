import {useState} from 'react';
import {SubjectPlanVersionControllerApi} from '../api/apis/SubjectPlanVersionControllerApi';
import {getApiConfig} from '../api/apiConfig';
import {VersionComparisonDto} from '../api/models';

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
      const api = new SubjectPlanVersionControllerApi(getApiConfig());
      const result = await api.compareVersions({sourceVersionId, targetVersionId});
      setData(result);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'UNKNOWN_ERROR';
      setError(message);
      console.error('Chyba při porovnávání verzí:', err);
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
