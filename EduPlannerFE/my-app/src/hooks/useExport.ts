import {useState} from 'react';
import {ExportControllerApi} from '../api/apis/ExportControllerApi';
import {getApiConfig} from '../api/apiConfig';
import {formatApiError} from '../utils';

interface UseExportReturn {
  previewPdf: (versionId: string) => Promise<void>;
  previewBulkPdf: (versionIds: string[]) => Promise<void>;
  downloadPdf: (versionId: string, filename?: string) => Promise<void>;
  downloadBulkPdf: (versionIds: string[], filename?: string) => Promise<void>;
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

  const previewBulkPdf = async (versionIds: string[]): Promise<void> => {
    try {
      setLoading(true);
      setError(null);
      const api = new ExportControllerApi(getApiConfig());
      const response = await api.bulkExportRaw({
        bulkExportRequestDto: {
          subjectPlanVersionIds: versionIds,
          exportFormat: 'SINGLE_PDF' as any,
        },
      });

      const blob = await response.raw.blob();
      const url = URL.createObjectURL(blob);
      setPdfUrl(url);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error generating bulk PDF preview:', err);
    } finally {
      setLoading(false);
    }
  };

  const downloadPdf = async (versionId: string, filename?: string): Promise<void> => {
    try {
      setLoading(true);
      setError(null);
      const api = new ExportControllerApi(getApiConfig());
      const response = await api.exportSingleRaw({subjectPlanVersionId: versionId});

      const blob = await response.raw.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename || 'plan.pdf';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error downloading PDF:', err);
    } finally {
      setLoading(false);
    }
  };

  const downloadBulkPdf = async (versionIds: string[], filename?: string): Promise<void> => {
    try {
      setLoading(true);
      setError(null);
      const api = new ExportControllerApi(getApiConfig());
      const response = await api.bulkExportRaw({
        bulkExportRequestDto: {
          subjectPlanVersionIds: versionIds,
          exportFormat: 'SINGLE_PDF' as any,
        },
      });

      const blob = await response.raw.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename || 'kurikulum.pdf';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error downloading bulk PDF:', err);
    } finally {
      setLoading(false);
    }
  };

  return {
    previewPdf,
    previewBulkPdf,
    downloadPdf,
    downloadBulkPdf,
    pdfUrl,
    clearPreview,
    loading,
    error,
  };
};
