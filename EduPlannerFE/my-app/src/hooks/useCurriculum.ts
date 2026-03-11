import { useState, useCallback } from 'react';
import { CurriculumControllerApi } from '../api/apis';
import { CurriculumDto, CurriculumEntryDto, CurriculumCompletionDto } from '../api/models';
import { getApiConfig, getApiConfigSilent } from '../api/apiConfig';
import { t } from '../utils';

interface UseCurriculumReturn {
  curriculum: CurriculumDto | null;
  completion: CurriculumCompletionDto | null;
  loading: boolean;
  error: string | null;
  fetchCurriculum: (year: number) => Promise<void>;
  saveCurriculum: (year: number, entries: CurriculumEntryDto[]) => Promise<void>;
}

export const useCurriculum = (): UseCurriculumReturn => {
  const [curriculum, setCurriculum] = useState<CurriculumDto | null>(null);
  const [completion, setCompletion] = useState<CurriculumCompletionDto | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchCurriculum = useCallback(async (year: number) => {
    try {
      setLoading(true);
      setError(null);
      // getCurriculum uses silent config — 404 is expected when no curriculum is defined yet
      const silentApi = new CurriculumControllerApi(getApiConfigSilent());
      const api = new CurriculumControllerApi(getApiConfig());

      // Fetch curriculum and completion in parallel
      // 404 on curriculum means no curriculum defined (not an error)
      const [curriculumResult, completionResult] = await Promise.allSettled([
        silentApi.getCurriculum({ year }),
        api.getCompletion({ year }),
      ]);

      if (curriculumResult.status === 'fulfilled') {
        setCurriculum(curriculumResult.value);
      } else {
        // 404 = not defined yet
        setCurriculum(null);
      }

      if (completionResult.status === 'fulfilled') {
        setCompletion(completionResult.value);
      } else {
        console.error('Failed to fetch curriculum completion:', completionResult.reason);
        setCompletion(null);
      }
    } catch (err) {
      setError(t('curriculum.errors.loadFailed'));
      console.error('Error fetching curriculum:', err);
    } finally {
      setLoading(false);
    }
  }, []);

  const saveCurriculum = useCallback(async (year: number, entries: CurriculumEntryDto[]) => {
    try {
      setLoading(true);
      setError(null);
      const api = new CurriculumControllerApi(getApiConfig());
      const result = await api.upsertCurriculum({ year, curriculumEntryDto: entries });
      setCurriculum(result);
    } catch (err) {
      setError(t('curriculum.errors.saveFailed'));
      console.error('Error saving curriculum:', err);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  return { curriculum, completion, loading, error, fetchCurriculum, saveCurriculum };
};
