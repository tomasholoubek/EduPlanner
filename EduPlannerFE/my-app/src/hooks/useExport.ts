import {useState} from 'react';
import {ExportControllerApi} from '../api/apis/ExportControllerApi';
import {getApiConfig} from '../api/apiConfig';
import {formatApiError} from '../utils';

interface UseExportReturn {
  previewPdf: (versionId: string) => Promise<void>;
  pdfUrl: string | null;
  clearPreview: () => void;
  loading: boolean;
  error: string | null;
}

export const useExport = (): UseExportReturn => {
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [pdfUrl, setPdfUrl] = useState<string | null>(null);

  const clearPreview = () => {
    if (pdfUrl) {
      URL.revokeObjectURL(pdfUrl);
      setPdfUrl(null);
    }
  };

  const previewPdf = async (versionId: string): Promise<void> => {
    try {
      setLoading(true);
      setError(null);
      const api = new ExportControllerApi(getApiConfig());
      const response = await api.exportSingleRaw({subjectPlanVersionId: versionId});

      const blob = await response.raw.blob();
      const url = URL.createObjectURL(blob);
      setPdfUrl(url);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error generating PDF preview:', err);
    } finally {
      setLoading(false);
    }
  };

  return {
    previewPdf,
    pdfUrl,
    clearPreview,
    loading,
    error,
  };
};
