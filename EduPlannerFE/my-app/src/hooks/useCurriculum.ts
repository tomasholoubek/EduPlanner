import { useState, useCallback } from 'react';
import { CurriculumControllerApi } from '../api/apis';
import { CurriculumDto, CurriculumEntryDto, CurriculumCompletionDto } from '../api/models';
import { getApiConfig } from '../api/apiConfig';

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
      const api = new CurriculumControllerApi(getApiConfig());

      // Fetch curriculum and completion in parallel
      // 404 on curriculum means no curriculum defined (not an error)
      const [curriculumResult, completionResult] = await Promise.allSettled([
        api.getCurriculum({ year }),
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
        setCompletion(null);
      }
    } catch (err) {
      setError('Nepodařilo se načíst kurikulum');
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
      setError('Nepodařilo se uložit kurikulum');
      console.error('Error saving curriculum:', err);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  return { curriculum, completion, loading, error, fetchCurriculum, saveCurriculum };
};
