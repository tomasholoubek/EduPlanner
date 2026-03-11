import React, { useEffect, useState, useCallback } from 'react';
import {
  Alert, Box, Button, Chip, CircularProgress, MenuItem,
  Select, SelectChangeEvent, Tooltip, Typography, Paper,
} from '@mui/material';
import { Download as DownloadIcon, Edit as EditIcon, Cancel as CancelIcon, Settings as SettingsIcon, Visibility as VisibilityIcon } from '@mui/icons-material';
import { SubjectControllerApi } from '../api/apis';
import { CurriculumEntryDto, CurriculumStatusEntryDto, SubjectDto } from '../api/models';
import { getApiConfig } from '../api/apiConfig';
import { useCurriculum } from '../hooks/useCurriculum';
import { useExport } from '../hooks/useExport';
import ExportConfigDialog from '../components/ExportConfigDialog';
import PdfPreviewDialog from '../components/PdfPreviewDialog';
import { t } from '../utils';

const GRADES = [
  { value: 'FIRST', label: 'I.' },
  { value: 'SECOND', label: 'II.' },
  { value: 'THIRD', label: 'III.' },
  { value: 'FOURTH', label: 'IV.' },
] as const;

type GradeValue = typeof GRADES[number]['value'];

const YEARS = [2024, 2025, 2026, 2027, 2028];

const statusColors: Record<string, 'default' | 'warning' | 'success'> = {
  NO_PLAN: 'default',
  NO_APPROVED_VERSION: 'warning',
  APPROVED: 'success',
};

const statusLabels: Record<string, string> = {
  NO_PLAN: t('curriculum.status.NO_PLAN'),
  NO_APPROVED_VERSION: t('curriculum.status.NO_APPROVED_VERSION'),
  APPROVED: t('curriculum.status.APPROVED'),
};

// editState: subjectId → set of selected grade values
type EditState = Record<string, Set<GradeValue>>;

const Curriculum: React.FC = () => {
  const [schoolYear, setSchoolYear] = useState<number>(() => {
    const saved = localStorage.getItem('selectedSchoolYear');
    return saved ? Number(saved) : new Date().getFullYear();
  });
  const [editMode, setEditMode] = useState(false);
  const [editState, setEditState] = useState<EditState>({});
  const [subjects, setSubjects] = useState<SubjectDto[]>([]);
  const [configDialogOpen, setConfigDialogOpen] = useState(false);
  const [previewOpen, setPreviewOpen] = useState(false);

  const { curriculum, completion, loading, error, fetchCurriculum, saveCurriculum } = useCurriculum();
  const { previewBulkPdf, downloadBulkPdf, pdfUrl, clearPreview, loading: exportLoading, error: exportError } = useExport();

  useEffect(() => {
    fetchCurriculum(schoolYear);
  }, [schoolYear, fetchCurriculum]);

  useEffect(() => {
    const api = new SubjectControllerApi(getApiConfig());
    api.getAllSubjects().then(setSubjects).catch(console.error);
  }, []);


  const handleYearChange = (e: SelectChangeEvent<number>) => {
    const year = Number(e.target.value);
    setSchoolYear(year);
    localStorage.setItem('selectedSchoolYear', year.toString());
    setEditMode(false);
  };

  const buildEditState = useCallback((entries: CurriculumEntryDto[] | undefined, allSubjects: SubjectDto[]): EditState => {
    // Start with all subjects having no grades selected
    const state: EditState = {};
    allSubjects.forEach(s => { if (s.id) state[s.id] = new Set(); });
    // Mark grades that are already in the curriculum
    entries?.forEach(e => {
      if (e.subjectId && e.grade) {
        if (!state[e.subjectId]) state[e.subjectId] = new Set();
        state[e.subjectId].add(e.grade as GradeValue);
      }
    });
    return state;
  }, []);

  const handleEditStart = () => {
    setEditState(buildEditState(curriculum?.entries, subjects));
    setEditMode(true);
  };

  const handleCancel = () => {
    setEditMode(false);
    setEditState({});
  };

  const handleSave = async () => {
    // Flatten editState into CurriculumEntryDto[]
    const entries: CurriculumEntryDto[] = [];
    Object.entries(editState).forEach(([subjectId, grades]) => {
      grades.forEach(grade => entries.push({ subjectId, grade: grade as any }));
    });
    await saveCurriculum(schoolYear, entries);
    await fetchCurriculum(schoolYear);
    setEditMode(false);
  };

  const toggleGrade = (subjectId: string, grade: GradeValue) => {
    setEditState(prev => {
      const current = new Set(prev[subjectId] ?? []);
      if (current.has(grade)) {
        current.delete(grade);
      } else {
        current.add(grade);
      }
      return { ...prev, [subjectId]: current };
    });
  };

  const getApprovedVersionIds = (): string[] => {
    if (!completion?.allApproved) return [];
    return completion.entries
      ?.filter(e => e.status === 'APPROVED' && e.approvedVersionId)
      .map(e => e.approvedVersionId!) ?? [];
  };

  const handleExport = async () => {
    const ids = getApprovedVersionIds();
    if (ids.length === 0) return;
    await downloadBulkPdf(ids, `kurikulum-${schoolYear}.pdf`);
  };

  const handlePreview = async () => {
    const ids = getApprovedVersionIds();
    if (ids.length === 0) return;
    setPreviewOpen(true);
    await previewBulkPdf(ids);
  };

  const handlePreviewClose = () => {
    setPreviewOpen(false);
    clearPreview();
  };

  const allApproved = completion?.allApproved ?? false;

  // For view mode: group completion entries by subjectId
  const completionBySubject = (completion?.entries ?? []).reduce<Record<string, CurriculumStatusEntryDto[]>>((acc, e) => {
    const key = e.subjectId ?? '';
    if (!acc[key]) acc[key] = [];
    acc[key]!.push(e);
    return acc;
  }, {});

  // Subjects that appear in the curriculum (for view mode)
  const subjectsInCurriculum = subjects.filter(s => s.id && completionBySubject[s.id!]?.length);

  return (
    <Box>
      {/* Header */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
        <Box>
          <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>{t('curriculum.title')}</Typography>
          <Typography variant="body1" color="text.secondary">{t('curriculum.subtitle')}</Typography>
        </Box>
        <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
          <Select value={schoolYear} onChange={handleYearChange} size="small" sx={{ minWidth: 120 }}>
            {YEARS.map(y => <MenuItem key={y} value={y}>{y}</MenuItem>)}
          </Select>
          {!editMode ? (
            <Button variant="outlined" startIcon={<EditIcon />} onClick={handleEditStart} sx={{ textTransform: 'none' }}>
              {curriculum ? t('curriculum.editButton') : t('curriculum.defineButton')}
            </Button>
          ) : (
            <>
              <Button variant="contained" onClick={handleSave} sx={{ textTransform: 'none' }}>{t('curriculum.saveButton')}</Button>
              <Button variant="outlined" startIcon={<CancelIcon />} onClick={handleCancel} sx={{ textTransform: 'none' }}>{t('curriculum.cancelButton')}</Button>
            </>
          )}
          <Button
            variant="outlined"
            startIcon={<SettingsIcon />}
            onClick={() => setConfigDialogOpen(true)}
            sx={{ textTransform: 'none' }}
          >
            {t('curriculum.changeConfig')}
          </Button>
          <Tooltip title={!allApproved ? t('curriculum.exportTooltipIncomplete') : ''}>
            <span>
              <Button
                variant="outlined"
                startIcon={<VisibilityIcon />}
                disabled={!allApproved || exportLoading}
                onClick={handlePreview}
                sx={{ textTransform: 'none' }}
              >
                {t('curriculum.previewButton')}
              </Button>
            </span>
          </Tooltip>
          <Tooltip title={!allApproved ? t('curriculum.exportTooltipIncomplete') : ''}>
            <span>
              <Button
                variant="contained"
                startIcon={<DownloadIcon />}
                disabled={!allApproved || exportLoading}
                onClick={handleExport}
                sx={{ textTransform: 'none' }}
              >
                {t('curriculum.generateBulkButton')}
              </Button>
            </span>
          </Tooltip>
        </Box>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 3 }}>{error}</Alert>}
      {loading && <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}><CircularProgress /></Box>}

      {/* View mode */}
      {!loading && !editMode && (
        <>
          {!curriculum && (
            <Box sx={{ textAlign: 'center', py: 8 }}>
              <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
                {t('curriculum.emptyState.title')}
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                {t('curriculum.emptyState.subtitle')}
              </Typography>
            </Box>
          )}
          {curriculum && subjectsInCurriculum.length > 0 && (
            <Paper sx={{ overflow: 'hidden' }}>
              {subjectsInCurriculum.map((subject, idx) => {
                const entries = completionBySubject[subject.id!] ?? [];
                return (
                  <Box
                    key={subject.id}
                    sx={{
                      display: 'flex',
                      alignItems: 'center',
                      px: 3,
                      py: 2,
                      borderBottom: idx < subjectsInCurriculum.length - 1 ? '1px solid' : 'none',
                      borderColor: 'divider',
                    }}
                  >
                    <Typography sx={{ minWidth: 200, fontWeight: 500 }}>{subject.name}</Typography>
                    <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                      {GRADES.map(grade => {
                        const entry = entries.find(e => e.grade === grade.value);
                        if (!entry) return null;
                        return (
                          <Chip
                            key={grade.value}
                            label={`${grade.label} — ${statusLabels[entry.status ?? 'NO_PLAN']}`}
                            size="small"
                            color={statusColors[entry.status ?? 'NO_PLAN']}
                          />
                        );
                      })}
                    </Box>
                  </Box>
                );
              })}
            </Paper>
          )}
        </>
      )}

      <ExportConfigDialog
        open={configDialogOpen}
        onClose={() => setConfigDialogOpen(false)}
      />

      <PdfPreviewDialog
        open={previewOpen}
        url={pdfUrl}
        onClose={handlePreviewClose}
        loading={exportLoading}
        error={exportError}
        title={t('curriculum.previewTitle')}
      />

      {/* Edit mode */}
      {!loading && editMode && (
        <Paper sx={{ overflow: 'hidden' }}>
          {subjects.map((subject, idx) => {
            const selectedGrades = editState[subject.id!] ?? new Set();
            return (
              <Box
                key={subject.id}
                sx={{
                  display: 'flex',
                  alignItems: 'center',
                  px: 3,
                  py: 2,
                  borderBottom: idx < subjects.length - 1 ? '1px solid' : 'none',
                  borderColor: 'divider',
                }}
              >
                <Typography sx={{ minWidth: 200, fontWeight: 500 }}>{subject.name}</Typography>
                <Box sx={{ display: 'flex', gap: 1 }}>
                  {GRADES.map(grade => {
                    const selected = selectedGrades.has(grade.value);
                    return (
                      <Chip
                        key={grade.value}
                        label={grade.label}
                        size="small"
                        onClick={() => toggleGrade(subject.id!, grade.value)}
                        color={selected ? 'primary' : 'default'}
                        variant={selected ? 'filled' : 'outlined'}
                        sx={{ cursor: 'pointer' }}
                      />
                    );
                  })}
                </Box>
              </Box>
            );
          })}
        </Paper>
      )}
    </Box>
  );
};

export default Curriculum;
