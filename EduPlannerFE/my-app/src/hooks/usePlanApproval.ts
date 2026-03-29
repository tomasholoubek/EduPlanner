import { useState } from 'react';
import { SubjectPlanVersionControllerApi } from '../api/apis/SubjectPlanVersionControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { SubjectPlanVersionDto } from '../api/models';
import { formatApiError } from '../utils';
import { planEventBus } from '../utils/planEventBus';

interface UsePlanApprovalReturn {
  approvePlan: (planId: string, comment?: string) => Promise<SubjectPlanVersionDto | null>;
  rejectPlan: (planId: string, reason: string) => Promise<SubjectPlanVersionDto | null>;
  loading: boolean;
  error: string | null;
}

export const usePlanApproval = (): UsePlanApprovalReturn => {
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const approvePlan = async (
    planId: string,
    comment?: string
  ): Promise<SubjectPlanVersionDto | null> => {
    try {
      setLoading(true);
      setError(null);
      const api = new SubjectPlanVersionControllerApi(getApiConfig());
      const result = await api.approvePlan({
        id: planId,
        approveRequestDto: comment ? { approvalComment: comment } : undefined,
      });
      planEventBus.emit();
      return result;
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error approving plan:', err);
      return null;
    } finally {
      setLoading(false);
    }
  };

  const rejectPlan = async (
    planId: string,
    reason: string
  ): Promise<SubjectPlanVersionDto | null> => {
    try {
      setLoading(true);
      setError(null);
      const api = new SubjectPlanVersionControllerApi(getApiConfig());
      const result = await api.rejectPlan({
        id: planId,
        rejectRequestDto: { rejectionReason: reason },
      });
      planEventBus.emit();
      return result;
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error rejecting plan:', err);
      return null;
    } finally {
      setLoading(false);
    }
  };

  return {
    approvePlan,
    rejectPlan,
    loading,
    error,
  };
};
