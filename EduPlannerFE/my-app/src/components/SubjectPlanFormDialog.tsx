import React, { useState, useEffect } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Box,
  Typography,
  IconButton,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from '@mui/material';
import { Close as CloseIcon } from '@mui/icons-material';
import { SubjectDto, SubjectDtoGradesEnum, SubjectPlanDtoGradeEnum } from '../api/models';
import { t, translateEnum } from '../utils';

interface SubjectPlanFormDialogProps {
  open: boolean;
  onClose: () => void;
  onSubmit: (subjectId: string, schoolYear: number, grade: SubjectPlanDtoGradeEnum) => Promise<void>;
  subjects: SubjectDto[];
  initialSubjectId?: string;
  initialSchoolYear?: number;
}

const SubjectPlanFormDialog: React.FC<SubjectPlanFormDialogProps> = ({
  open,
  onClose,
  onSubmit,
  subjects,
  initialSubjectId,
  initialSchoolYear,
}) => {
  const [subjectId, setSubjectId] = useState(initialSubjectId || '');
  const [schoolYear, setSchoolYear] = useState<number>(initialSchoolYear || new Date().getFullYear());
  const [grade, setGrade] = useState<SubjectPlanDtoGradeEnum | ''>('');
  const [loading, setLoading] = useState(false);

  const allGradeOptions = [
    { label: translateEnum.grade(SubjectPlanDtoGradeEnum.First), value: SubjectPlanDtoGradeEnum.First },
    { label: translateEnum.grade(SubjectPlanDtoGradeEnum.Second), value: SubjectPlanDtoGradeEnum.Second },
    { label: translateEnum.grade(SubjectPlanDtoGradeEnum.Third), value: SubjectPlanDtoGradeEnum.Third },
    { label: translateEnum.grade(SubjectPlanDtoGradeEnum.Fourth), value: SubjectPlanDtoGradeEnum.Fourth },
  ];

  const selectedSubject = subjects.find((s) => s.id === subjectId);
  const gradeOptions = selectedSubject?.grades?.length
    ? allGradeOptions.filter((opt) => selectedSubject.grades!.includes(opt.value as unknown as SubjectDtoGradesEnum))
    : allGradeOptions;

  useEffect(() => {
    if (initialSubjectId) setSubjectId(initialSubjectId);
    if (initialSchoolYear) setSchoolYear(initialSchoolYear);
  }, [initialSubjectId, initialSchoolYear]);

  // When subject changes, set grade to the lowest available grade
  useEffect(() => {
    if (gradeOptions.length > 0) {
      setGrade(gradeOptions[0].value);
    } else {
      setGrade('');
    }
  }, [subjectId]);

  const handleSubmit = async () => {
    if (!subjectId || !schoolYear || !grade) return;

    setLoading(true);
    try {
      await onSubmit(subjectId, schoolYear, grade as SubjectPlanDtoGradeEnum);
      onClose();
    } catch (error) {
      console.error('Error submitting subject plan:', error);
    } finally {
      setLoading(false);
    }
  };

  const years = [2024, 2025, 2026, 2027, 2028];

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle sx={{ m: 0, p: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h6" component="div" sx={{ fontWeight: 600 }}>
          {t('subjectPlanForm.title')}
        </Typography>
        <IconButton onClick={onClose} size="small">
          <CloseIcon />
        </IconButton>
      </DialogTitle>
      <DialogContent>
        <Box sx={{ mt: 1, display: 'flex', flexDirection: 'column', gap: 3 }}>
          <FormControl fullWidth>
            <InputLabel>{t('subjectPlanForm.subjectLabel')}</InputLabel>
            <Select
              value={subjectId}
              label={t('subjectPlanForm.subjectLabel')}
              onChange={(e) => setSubjectId(e.target.value)}
            >
              {subjects.map((subject) => (
                <MenuItem key={subject.id} value={subject.id}>
                  {subject.name}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>{t('subjectPlanForm.schoolYearLabel')}</InputLabel>
            <Select
              value={schoolYear}
              label={t('subjectPlanForm.schoolYearLabel')}
              onChange={(e) => setSchoolYear(Number(e.target.value))}
            >
              {years.map((year) => (
                <MenuItem key={year} value={year}>
                  {year}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>{t('subjectPlanForm.gradeLabel')}</InputLabel>
            <Select
              value={grade}
              label={t('subjectPlanForm.gradeLabel')}
              onChange={(e) => setGrade(e.target.value as SubjectPlanDtoGradeEnum)}
            >
              {gradeOptions.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
        </Box>
      </DialogContent>
      <DialogActions sx={{ p: 2 }}>
        <Button
          fullWidth
          variant="contained"
          onClick={handleSubmit}
          disabled={loading || !subjectId || !schoolYear || !grade}
          sx={{
            py: 1.5,
            textTransform: 'none',
            fontWeight: 600,
            borderRadius: 2,
          }}
        >
          {loading ? t('common.saving') : t('subjectPlanForm.createButton')}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default SubjectPlanFormDialog;
