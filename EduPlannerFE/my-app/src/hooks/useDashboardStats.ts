import { useState, useEffect } from 'react';
import { DashboardControllerApi } from '../api/apis/DashboardControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { DashboardStatsDto } from '../api/models';
import { formatApiError } from '../utils';

interface UseDashboardStatsReturn {
  stats: DashboardStatsDto | null;
  loading: boolean;
  error: string | null;
  refetch: () => Promise<void>;
}

export const useDashboardStats = (): UseDashboardStatsReturn => {
  const [stats, setStats] = useState<DashboardStatsDto | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchStats = async () => {
    try {
      setLoading(true);
      setError(null);
      const api = new DashboardControllerApi(getApiConfig());
      const data = await api.getDashboardStats();
      setStats(data);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error fetching dashboard stats:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, []);

  return {
    stats,
    loading,
    error,
    refetch: fetchStats,
  };
};
