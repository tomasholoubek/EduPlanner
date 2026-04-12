import { useState, useEffect } from 'react';
import { SubjectPlanVersionControllerApi } from '../api/apis/SubjectPlanVersionControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { SubjectPlanVersionDto } from '../api/models';
import { formatApiError } from '../utils';
import { planEventBus } from '../utils/planEventBus';

interface UsePendingApprovalPlansReturn {
  plans: SubjectPlanVersionDto[];
  loading: boolean;
  error: string | null;
  refetch: () => Promise<void>;
}

export const usePendingApprovalPlans = (enabled: boolean = true): UsePendingApprovalPlansReturn => {
  const [plans, setPlans] = useState<SubjectPlanVersionDto[]>([]);
  const [loading, setLoading] = useState<boolean>(enabled);
  const [error, setError] = useState<string | null>(null);

  const fetchPlans = async () => {
    if (!enabled) return;
    try {
      setLoading(true);
      setError(null);
      const api = new SubjectPlanVersionControllerApi(getApiConfig());
      const data = await api.getPendingApprovalPlans();
      setPlans(data);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error fetching pending approval plans:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPlans();
  }, [enabled]);

  useEffect(() => {
    return planEventBus.subscribe(fetchPlans);
  }, [enabled]);

  return {
    plans,
    loading,
    error,
    refetch: fetchPlans,
  };
};
