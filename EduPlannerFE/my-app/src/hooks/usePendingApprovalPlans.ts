import { useState, useEffect } from 'react';
import { SubjectPlanVersionControllerApi } from '../api/apis/SubjectPlanVersionControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { SubjectPlanVersionDto } from '../api/models';
import { formatApiError } from '../utils';

interface UsePendingApprovalPlansReturn {
  plans: SubjectPlanVersionDto[];
  loading: boolean;
  error: string | null;
  refetch: () => Promise<void>;
}

export const usePendingApprovalPlans = (): UsePendingApprovalPlansReturn => {
  const [plans, setPlans] = useState<SubjectPlanVersionDto[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchPlans = async () => {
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
  }, []);

  return {
    plans,
    loading,
    error,
    refetch: fetchPlans,
  };
};
